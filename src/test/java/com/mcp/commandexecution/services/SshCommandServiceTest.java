package com.mcp.commandexecution.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.mcp.commandexecution.config.SshProperties;
import com.mcp.commandexecution.dtos.SshCommandResult;

class SshCommandServiceTest {

    private SshProperties properties;
    private JSch jsch;
    private Session session;
    private ChannelExec channel;
    private SshCommandService service;

    @BeforeEach
    void setUp() throws Exception {
        properties = new SshProperties();
        properties.setHost("example.com");
        properties.setPort(2222);
        properties.setUsername("deploy");
        properties.setPrivateKeyPath("/keys/id_ed25519");
        properties.setPrivateKeyPassphrase("secret-pass");
        properties.setKnownHostsPath("/keys/known_hosts");
        properties.setStrictHostKeyChecking("yes");
        properties.setConnectTimeoutMs(5000);
        properties.setCommandTimeoutMs(5000);

        jsch = mock(JSch.class);
        session = mock(Session.class);
        channel = mock(ChannelExec.class);

        when(jsch.getSession("deploy", "example.com", 2222)).thenReturn(session);
        when(session.openChannel("exec")).thenReturn(channel);
        when(session.isConnected()).thenReturn(true);
        when(channel.isConnected()).thenReturn(true);

        service = new SshCommandService(properties, () -> jsch);
    }

    @Test
    void executesCommandWithPrivateKeyAndReturnsOutput() throws Exception {
        when(channel.getInputStream()).thenReturn(streamOf("deploy ok\n"));
        when(channel.getErrStream()).thenReturn(streamOf(""));
        when(channel.isClosed()).thenReturn(true);
        when(channel.getExitStatus()).thenReturn(0);

        SshCommandResult result = service.execute("echo deploy ok");

        assertThat(result.exitCode()).isEqualTo(0);
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.stdout()).isEqualTo("deploy ok\n");
        assertThat(result.stderr()).isEmpty();

        verify(jsch).setKnownHosts("/keys/known_hosts");
        verify(jsch).addIdentity("/keys/id_ed25519", "secret-pass".getBytes(StandardCharsets.UTF_8));
        verify(session).setConfig("StrictHostKeyChecking", "yes");
        verify(session).connect(5000);
        verify(channel).setCommand("echo deploy ok");
        verify(channel).setInputStream(null);
        verify(channel).connect(5000);
        verify(channel).disconnect();
        verify(session).disconnect();
    }

    @Test
    void executesCommandWithPasswordAndCapturesStderrAndNonZeroExit() throws Exception {
        properties.setPrivateKeyPath("");
        properties.setPrivateKeyPassphrase("");
        properties.setPassword("my-password");
        properties.setKnownHostsPath("");
        properties.setStrictHostKeyChecking("no");

        when(channel.getInputStream()).thenReturn(streamOf("partial"));
        when(channel.getErrStream()).thenReturn(streamOf("boom"));
        when(channel.isClosed()).thenReturn(true);
        when(channel.getExitStatus()).thenReturn(1);

        SshCommandResult result = service.execute("false");

        assertThat(result.exitCode()).isEqualTo(1);
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.stdout()).isEqualTo("partial");
        assertThat(result.stderr()).isEqualTo("boom");

        verify(session).setPassword("my-password".getBytes(StandardCharsets.UTF_8));
        verify(session).setConfig("StrictHostKeyChecking", "no");
        verify(channel).disconnect();
        verify(session).disconnect();
    }

    @Test
    void rejectsBlankCommand() {
        assertThatThrownBy(() -> service.execute("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsMissingHost() {
        properties.setHost("");

        assertThatThrownBy(() -> service.execute("ls"))
                .isInstanceOf(SshExecutionException.class)
                .hasMessageContaining("SSH_HOST");
    }

    @Test
    void rejectsMissingUsername() {
        properties.setUsername("");

        assertThatThrownBy(() -> service.execute("ls"))
                .isInstanceOf(SshExecutionException.class)
                .hasMessageContaining("SSH_USERNAME");
    }

    @Test
    void rejectsInvalidPort() {
        properties.setPort(0);

        assertThatThrownBy(() -> service.execute("ls"))
                .isInstanceOf(SshExecutionException.class)
                .hasMessageContaining("SSH_PORT");
    }

    @Test
    void rejectsMissingAuthentication() {
        properties.setPassword("");
        properties.setPrivateKeyPath("");

        assertThatThrownBy(() -> service.execute("ls"))
                .isInstanceOf(SshExecutionException.class)
                .hasMessageContaining("SSH_PRIVATE_KEY_PATH")
                .hasMessageContaining("SSH_PASSWORD");
    }

    @Test
    void wrapsJschExceptionAndDisconnectsResources() throws Exception {
        when(session.openChannel("exec")).thenThrow(new JSchException("channel error"));

        assertThatThrownBy(() -> service.execute("ls"))
                .isInstanceOf(SshExecutionException.class)
                .hasMessageContaining("channel error");

        verify(session).disconnect();
    }

    @Test
    void throwsOnCommandTimeoutAndDisconnectsResources() throws Exception {
        properties.setCommandTimeoutMs(50);

        when(channel.getInputStream()).thenReturn(streamOf(""));
        when(channel.getErrStream()).thenReturn(streamOf(""));
        when(channel.isClosed()).thenReturn(false);

        assertThatThrownBy(() -> service.execute("sleep 10"))
                .isInstanceOf(SshExecutionException.class)
                .hasMessageContaining("timed out");

        verify(channel).disconnect();
        verify(session).disconnect();
    }

    private InputStream streamOf(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }
}
