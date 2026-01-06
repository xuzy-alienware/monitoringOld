package com.bluezence.stock.utils;

import cn.hutool.extra.ssh.JschUtil;
import cn.hutool.extra.ssh.Sftp;

public class SftpUtil {

    public static Sftp getSftp(String host, int port, String username, String password) {
        return JschUtil.createSftp(host, port, username, password);
    }

}
