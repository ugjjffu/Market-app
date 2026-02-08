package com.example.plantmarket.Controller;

import com.example.plantmarket.Common.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/imgCaption")
@CrossOrigin("*")
public class ImgCaptionController {
    @RequestMapping("/generateImgCaption")
    public R generateImgCaption(HttpServletRequest request) throws IOException {
        return new R();
    }
    @RequestMapping("/fetchImgCaptionByUser")
    public R fetchImgCaptionByUser(HttpServletRequest request) throws IOException {
        return new R();
    }
}
