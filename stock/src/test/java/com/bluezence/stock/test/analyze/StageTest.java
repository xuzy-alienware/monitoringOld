package com.bluezence.stock.test.analyze;

import com.bluezence.stock.service.analyze.StageService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
public class StageTest {

    @Autowired
    private StageService analyzeService;

    /**
     * 分析阶段最低最高点
     */
    @Test
    public void testStage() {
//        String code = "002843";
        String code = null;
        analyzeService.analyzeStage(code);
    }
}
