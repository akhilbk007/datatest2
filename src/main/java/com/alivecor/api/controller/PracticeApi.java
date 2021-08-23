package com.alivecor.api.controller;

import com.alivecor.data.dto.response.MrnPrefixDto;
import com.alivecor.data.service.PracticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping("/api/practice")
public class PracticeApi {

    @Autowired
    private PracticeService practiceService;

    @GetMapping("/mrn-prefix")
    public ResponseEntity<MrnPrefixDto> getMrnPrefix() {
        return new ResponseEntity<>(practiceService.getPracticeMrnPrefix(), HttpStatus.OK);
    }
}
