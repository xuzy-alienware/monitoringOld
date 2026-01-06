package com.bluezence.stock.controller;

import com.bluezence.stock.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/transfer")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @RequestMapping("/info")
    @ResponseBody
    public String transfer() {
        transferService.transfer();
        return "OK";
    }

}
