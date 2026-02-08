package com.example.plantmarket.Controller;

import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@RestController
@RequestMapping("/caption")
@CrossOrigin("*")
public class CaptionController {
    @RequestMapping("/generateCaption")
    public R generateCaption(HttpServletRequest request) throws IOException {
        // 定义Python脚本的路径和参数
        JSONObject params =(JSONObject) request.getAttribute("params");
        String imgPath=params.getString("imgPath");
        String pythonScriptPath = "python infer_by_instance.py";
        String[] command = {
                "python", "infer_by_instance.py",
                "--prompt_ensemble",
                "--using_hard_prompt",
                "--soft_prompt_first",
                "--image_path", "./images/"+imgPath+".jpg"
        };

        // 调用Python脚本
        try {
            // 构造命令
            ProcessBuilder processBuilder = new ProcessBuilder(command);

            // 启动进程
            Process process = processBuilder.start();

            // 读取输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            // 读取错误输出（如果有）
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            while ((line = errorReader.readLine()) != null) {
                System.err.println(line);
            }

            // 等待进程结束
            int exitCode = process.waitFor();
            System.out.println("Python script exited with code: " + exitCode);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        return R.success("success");
    }
}