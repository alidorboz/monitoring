package com.designet.monitoring.deployments;

import com.jcraft.jsch.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

@Service
public class SshService {

    public String executeCommand(
            String host,
            int port,
            String username,
            String password,
            String privateKeyPath,
            String command
    ) {
        Session session = null;
        ChannelExec channel = null;

        try {
            JSch jsch = new JSch();

            if (privateKeyPath != null && !privateKeyPath.isBlank()) {
                jsch.addIdentity(privateKeyPath);
            }

            session = jsch.getSession(username, host, port);

            if ((privateKeyPath == null || privateKeyPath.isBlank())
                    && password != null
                    && !password.isBlank()) {
                session.setPassword(password);
            }

            session.setConfig("StrictHostKeyChecking", "no");
            session.connect(10000);

            channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand(command);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ByteArrayOutputStream errorStream = new ByteArrayOutputStream();

            channel.setOutputStream(outputStream);
            channel.setErrStream(errorStream);

            channel.connect(10000);

            while (!channel.isClosed()) {
                Thread.sleep(300);
            }

            String output = outputStream.toString(StandardCharsets.UTF_8);
            String error = errorStream.toString(StandardCharsets.UTF_8);

            if (channel.getExitStatus() != 0) {
                throw new RuntimeException(
                        "Remote command failed with exit status "
                                + channel.getExitStatus()
                                + ". Error: "
                                + error
                );
            }

            return output;

        } catch (JSchException e) {
            throw new RuntimeException("SSH connection failed: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("SSH command execution failed: " + e.getMessage(), e);
        } finally {
            if (channel != null) {
                channel.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
        }
    }
}
