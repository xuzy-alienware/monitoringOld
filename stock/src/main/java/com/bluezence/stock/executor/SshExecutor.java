package com.bluezence.stock.executor;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelExec;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public class SshExecutor {
    private String host = "192.168.249.128";
    private String user = "bi";
    private String password = "hadoop";

    public String executeCommand(String command) {
        Session session = null;
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(user, host, 22); // 默认SSH端口是22
            session.setPassword(password);
            session.setConfig("StrictHostKeyChecking", "no"); // 首次连接时可以设置为"no"，之后建议设置为"yes"以提高安全性
            session.connect();

            // 执行命令
            Channel channel = session.openChannel("exec");
            ((ChannelExec) channel).setCommand(command);
            channel.setInputStream(null);
            ((ChannelExec) channel).setErrStream(System.err); // 错误输出到标准错误流
            InputStream in = channel.getInputStream();
            channel.connect();

            StringBuilder output = new StringBuilder();
            byte[] tmp = new byte[1024];
            while (true) {
                while (in.available() > 0) {
                    int i = in.read(tmp, 0, 1024);
                    if (i < 0) break;
                    output.append(new String(tmp, 0, i)); // 将输出转换为字符串并追加到结果中
                }
                if (channel.isClosed()) {
                    if (in.available() > 0) continue; // 可能还有残留的输出数据未读出，继续读取剩余数据。
                    break;
                }
                try { Thread.sleep(1000); } catch (Exception ee) { } // 等待一会儿再检查状态，防止无限循环。可以根据实际情况调整等待时间。
            }
            channel.disconnect();


            return output.toString(); // 返回命令的输出结果字符串。
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.disconnect();
            }
        }
        return null;
    }
}
