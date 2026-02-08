package com.example.plantmarket.Controller;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.aggregations.*;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recommandation")
@CrossOrigin("*")
public class RecommandationController {
    @Autowired
    ESserviceImpl eSservice;
    @Autowired
    RedisUtils redisUtils;
    @PostMapping("/homepage")
    public R recommandationOfHomePage(HttpServletRequest request) throws Exception {
        System.out.println("检测到推荐请求");
        String token = request.getHeader("Authorization");
        String userAccount = (String) redisUtils.get(token);
        //聚合查询用户tag,配合访问量(先默认100)算出权重,根据权重推荐
        String topTenTags = eSservice.getTopTenTags(userAccount);
        List<ArticleDTO> articleDTOS = eSservice.searchArticles(topTenTags, 1);
        R<String> r = R.success("推荐查询文章成功");
        r.add("RecommandationResult",articleDTOS);
        return r;
    }
}
