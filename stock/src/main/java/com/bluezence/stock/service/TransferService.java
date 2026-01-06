package com.bluezence.stock.service;

import cn.hutool.extra.ssh.Sftp;
import com.alibaba.fastjson.JSON;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.entity.StockDivide;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockUpLimit;
import com.bluezence.stock.mapper.StockDivideMapper;
import com.bluezence.stock.mapper.StockInfoMapper;
import com.bluezence.stock.mapper.StockUpLimitMapper;
import com.bluezence.stock.utils.SftpUtil;
import com.jcraft.jsch.SftpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class TransferService {

    @Autowired
    private StockInfoMapper stockInfoMapper;

    @Autowired
    private StockUpLimitMapper stockUpLimitMapper;

    @Autowired
    private StockDivideMapper stockDivideMapper;

    @Autowired
    private StockOpenService stockOpenService;

    @Value("#{'${stock.transfer.hosts}'.split(',')}")
    private List<String> hosts;
    @Value("${stock.transfer.port}")
    private int port;
    @Value("${stock.transfer.username}")
    private String username;
    @Value("${stock.transfer.password}")
    private String password;
    @Value("${stock.transfer.remotePath}")
    private String remotePath;
    @Value("${stock.transfer.localPath}")
    private String localPath;

    @Value("${stock.upLimit.host}")
    private String host_limit;
    @Value("${stock.upLimit.port}")
    private int port_limit;
    @Value("${stock.upLimit.username}")
    private String username_limit;
    @Value("${stock.upLimit.password}")
    private String password_limit;
    @Value("${stock.upLimit.remotePath}")
    private String remotePath_limit;
    @Value("${stock.upLimit.localPath}")
    private String localPath_limit;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 生成本地文件并发送到目标主机
     */
    public void transfer() {
        ValueOperations<String, String> infoString =  redisTemplate.opsForValue();
        List<StockInfo> infos = JSON.parseArray(infoString.get(RedisKeyConstant.KEY_STOCK_INFO), StockInfo.class);
        String timestamp = String.valueOf(new Date().getTime());
        List<File> files = new ArrayList<>();
        List<StringBuffer> contents = new ArrayList<>();
        // 生成本地文件
        hosts.forEach(host -> {
            File dir = new File(localPath + File.separator + timestamp);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = null;
            try {
                file = new File(localPath + File.separator + timestamp + File.separator + host);
                file.createNewFile();
                files.add(file);
                contents.add(new StringBuffer());
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("File create fail, path is " + file.getAbsolutePath());
            }
        });
        int size = infos.size();
        int hostCount = hosts.size();
        // 生成文件内容
        for(int i = 0; i < size; i++) {
            contents.get(i % hostCount).append(infos.get(i).getMarket()+"."+infos.get(i).getCode()+"\n");
        }
        // 将内容写入到文件
        for(int i = 0; i < contents.size(); i++) {
            FileWriter writer = null;
            try {
                writer = new FileWriter(files.get(i));
                StringBuffer content = contents.get(i);
                writer.write(content.substring(0, content.lastIndexOf("\n")));
            } catch (IOException e) {
                System.out.println("New FileWriter fail, file is :" + files.get(i).getAbsolutePath());
            } finally {
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (IOException e) {
                        System.out.println("FileWriter close fail, file is :" + files.get(i).getAbsolutePath());
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        // 发送文件到目标主机
        files.forEach(file -> {
            Sftp sftp = SftpUtil.getSftp(file.getName(), port, username, password);
            boolean isExistDir = sftp.cd(remotePath);
            if(!isExistDir){
                sftp.mkdir(remotePath);
            }
            try {
                sftp.getClient().put(new FileInputStream(file),remotePath +  file.getName());
            } catch (SftpException | FileNotFoundException e) {
                throw new RuntimeException(e);
            }
        });

    }

    /**
     * 将每天的涨停股发送到主机
     */
    public void transferUpLimit() {
        List<StockUpLimit> todayLimit = stockUpLimitMapper.queryStockUpLimits(stockOpenService.getCurrentTradeDay());
        ValueOperations<String, String> values = redisTemplate.opsForValue();
        String infoString = values.get(RedisKeyConstant.KEY_STOCK_INFO);
        List<StockInfo> infos = JSON.parseArray(infoString, StockInfo.class);
        StringBuffer sb = new StringBuffer();
        todayLimit.forEach(limit -> {
            infos.stream()
                    .filter(info -> info.getCode().equals(limit.getCode()))
                    .forEach(info -> sb.append(info.getMarket() + "." + info.getCode() + "\n"));
        });
        if (sb.indexOf("\n") == -1) {
            return;
        }
        File file = new File(localPath_limit + File.separator + "limit.txt");
        FileWriter writer = null;
        try {
            file.createNewFile();
            writer = new FileWriter(file);
            writer.write(sb.substring(0, sb.lastIndexOf("\n")));
            writer.flush();
            // 发送文件
            Sftp sftp = SftpUtil.getSftp(host_limit, port_limit, username_limit, password_limit);
            boolean isExistDir = sftp.cd(remotePath_limit);
            if(!isExistDir){
                sftp.mkdir(remotePath_limit);
            }
            sftp.getClient().put(Files.newInputStream(file.toPath()),remotePath_limit +  file.getName());
        } catch (IOException | SftpException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                System.out.println("writer close failed");
            }
        }
    }

    /**
     * 将每天的涨停股发送到主机
     */
    public void transferDivide() {
        List<StockDivide> all = stockDivideMapper.queryAll();
        StringBuffer sb = new StringBuffer();
        all.forEach(divide -> {
            sb.append(divide.getCode() + "\n");
        });
        if (sb.indexOf("\n") == -1) {
            return;
        }
        File file = new File(localPath_limit + File.separator + "divide.txt");
        FileWriter writer = null;
        try {
            file.createNewFile();
            writer = new FileWriter(file);
            writer.write(sb.substring(0, sb.lastIndexOf("\n")));
            writer.flush();
            // 发送文件
            Sftp sftp = SftpUtil.getSftp(host_limit, port_limit, username_limit, password_limit);
            boolean isExistDir = sftp.cd(remotePath_limit);
            if(!isExistDir){
                sftp.mkdir(remotePath_limit);
            }
            sftp.getClient().put(Files.newInputStream(file.toPath()),remotePath_limit +  file.getName());
        } catch (IOException | SftpException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                System.out.println("writer close failed");
            }
        }
    }
}
