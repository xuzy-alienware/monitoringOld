package com.bluezence.stock;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Collections;

public class CodeGenerator {

    public static void main(String[] args) {
        FastAutoGenerator.create("jdbc:mysql://localhost:3306/stock?useUnicode=true&zeroDateTimeBehavior=convertToNull&autoReconnect=true&characterEncoding=utf-8",
                        "root", "123456")
            .globalConfig(builder -> {
                builder.author("xuzhenyu") // 设置作者
                        .enableSwagger() // 开启 swagger 模式
                        .fileOverride() // 覆盖已生成文件
                        .outputDir("D:\\workspace\\study\\stock\\src\\main\\java"); // 指定输出目录
            })
            .packageConfig(builder -> {
                builder.parent("com.bluezence.stock") // 设置父包名
//                        .moduleName("system") // 设置父包模块名
                        .pathInfo(Collections.singletonMap(OutputFile.xml, "D:\\workspace\\study\\stock\\src\\main" +
                                "\\resources\\sqlmaps")); // 设置mapperXml生成路径
            })
            .strategyConfig(builder -> {
                builder.addInclude("stock_info") // 设置需要生成的表名
//                        .addTablePrefix("t_", "c_")
                ; // 设置过滤表前缀
            })
            .templateEngine(new FreemarkerTemplateEngine()) // 使用Freemarker引擎模板，默认的是Velocity引擎模板
            .execute();
    }
}
