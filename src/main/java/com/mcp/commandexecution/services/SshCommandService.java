package com.mcp.commandexecution.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.mcp.commandexecution.config.SshProperties;
import com.mcp.commandexecution.dtos.SshCommandResult;

@Service
public class SshCommandService {

    private static final long POLL_INTERVAL_MS = 20L;

    private final SshProperties sshProperties;
    private final Supplier<JSch> jschSupplier;

    @Autowired
    public SshCommandService(SshProperties sshProperties) {
        this(sshProperties, JSch::new);
    }

    SshCommandService(SshProperties sshProperties, Supplier<JSch> jschSupplier) {
        this.sshProperties = sshProperties;
        this.jschSupplier = jschSupplier;
    }

    public SshCommandResult execute(String command) {
        if (isBlank(command)) {
            throw new IllegalArgumentException("SSH command must not be null or blank.");
        }

        validateConfiguration();

        Session session = null;
        ChannelExec channel = null;

        try {
            JSch jsch = jschSupplier.get();
            configureJsch(jsch);

            session = jsch.getSession(sshProperties.getUsername(), sshProperties.getHost(), sshProperties.getPort());
            configureSession(session);
            session.connect(sshProperties.getConnectTimeoutMs());

            channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand(command);
            channel.setInputStream(null);

            InputStream stdoutStream = channel.getInputStream();
            InputStream stderrStream = channel.getErrStream();

            channel.connect(sshProperties.getConnectTimeoutMs());

            AtomicReference<String> stdoutRef = new AtomicReference<>("");
            AtomicReference<String> stderrRef = new AtomicReference<>("");
            AtomicReference<IOException> streamErrorRef = new AtomicReference<>();

            Thread stdoutReader = startStreamReader("ssh-stdout-reader", stdoutStream, stdoutRef, streamErrorRef);
            Thread stderrReader = startStreamReader("ssh-stderr-reader", stderrStream, stderrRef, streamErrorRef);

            awaitCompletion(channel, stdoutReader, stderrReader);

            IOException streamError = streamErrorRef.get();
            if (streamError != null) {
                throw new SshExecutionException("Failed to read output from SSH command.", streamError);
            }

            return new SshCommandResult(channel.getExitStatus(), stdoutRef.get(), stderrRef.get());
        } catch (JSchException e) {
            throw new SshExecutionException("SSH execution failed: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new SshExecutionException("Failed to open SSH output streams: " + e.getMessage(), e);
        } finally {
            if (channel != null && channel.isConnected()) {
                channel.disconnect();
            }
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }
    }

    private void validateConfiguration() {
        if (isBlank(sshProperties.getHost())) {
            throw new SshExecutionException("SSH host is not configured. Set the SSH_HOST environment variable.");
        }
        if (sshProperties.getPort() < 1 || sshProperties.getPort() > 65535) {
            throw new SshExecutionException("SSH port must be between 1 and 65535. Check SSH_PORT.");
        }
        if (isBlank(sshProperties.getUsername())) {
            throw new SshExecutionException("SSH username is not configured. Set the SSH_USERNAME environment variable.");
        }
        if (isBlank(sshProperties.getPassword()) && isBlank(sshProperties.getPrivateKeyPath())) {
            throw new SshExecutionException(
                    "SSH authentication is not configured. Set SSH_PRIVATE_KEY_PATH or SSH_PASSWORD.");
        }
        if (sshProperties.getConnectTimeoutMs() <= 0) {
            throw new SshExecutionException("SSH connect timeout must be positive. Check SSH_CONNECT_TIMEOUT_MS.");
        }
        if (sshProperties.getCommandTimeoutMs() <= 0) {
            throw new SshExecutionException("SSH command timeout must be positive. Check SSH_COMMAND_TIMEOUT_MS.");
        }
    }

    private void configureJsch(JSch jsch) throws JSchException {
        if (!isBlank(sshProperties.getKnownHostsPath())) {
            jsch.setKnownHosts(sshProperties.getKnownHostsPath());
        }
        if (!isBlank(sshProperties.getPrivateKeyPath())) {
            if (!isBlank(sshProperties.getPrivateKeyPassphrase())) {
                jsch.addIdentity(
                        sshProperties.getPrivateKeyPath(),
                        sshProperties.getPrivateKeyPassphrase().getBytes(StandardCharsets.UTF_8));
            } else {
                jsch.addIdentity(sshProperties.getPrivateKeyPath());
            }
        }
    }

    private void configureSession(Session session) {
        if (!isBlank(sshProperties.getPassword())) {
            session.setPassword(sshProperties.getPassword().getBytes(StandardCharsets.UTF_8));
        }
        String strictHostKeyChecking = isBlank(sshProperties.getStrictHostKeyChecking())
                ? "yes"
                : sshProperties.getStrictHostKeyChecking();
        session.setConfig("StrictHostKeyChecking", strictHostKeyChecking);
    }

    private Thread startStreamReader(
            String name,
            InputStream stream,
            AtomicReference<String> target,
            AtomicReference<IOException> errorRef) {
        return Thread.ofVirtual().name(name).start(() -> {
            try {
                target.set(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                errorRef.compareAndSet(null, e);
            }
        });
    }

    private void awaitCompletion(ChannelExec channel, Thread stdoutReader, Thread stderrReader) {
        long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(sshProperties.getCommandTimeoutMs());
        while (!channel.isClosed() || stdoutReader.isAlive() || stderrReader.isAlive()) {
            if (System.nanoTime() >= deadlineNanos) {
                stdoutReader.interrupt();
                stderrReader.interrupt();
                throw new SshExecutionException(
                        "SSH command timed out after " + sshProperties.getCommandTimeoutMs() + " ms.");
            }
            try {
                Thread.sleep(POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                stdoutReader.interrupt();
                stderrReader.interrupt();
                throw new SshExecutionException("Interrupted while waiting for SSH command execution.", e);
            }
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
