package com.hmall.itemservice.SearchEnginTest;

import cn.hutool.json.JSONUtil;
import com.hmall.itemservice.domain.po.ItemDoc;
import org.apache.http.HttpHost;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.query.QuerySearchRequest;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class ElasticSearchTest {

    private RestHighLevelClient client;

    @BeforeEach
    void init() {
        client = new RestHighLevelClient(RestClient.builder(
                HttpHost.create("http://192.168.8.4:9200")
        ));
    }

    //测试MatchAll
    @Test
    void testMatchAll() throws IOException {
        //创建请求
        SearchRequest request = new SearchRequest("items");
        //添加请求体
        request.source().query(QueryBuilders.matchAllQuery());
        //解析请求结果
        SearchResponse search = client.search(request, RequestOptions.DEFAULT);
        System.out.println("总数 = " + search.getTotalShards());
        SearchHit[] searchHits = search.getHits().getHits();
        for (SearchHit hit : searchHits) {
            ItemDoc doc = JSONUtil.toBean(hit.getSourceAsString(), ItemDoc.class);
            System.out.println("doc = " + doc);
        }
    }

    //测试Match
    @Test
    void testMatch() throws IOException {
        //创建请求
        SearchRequest request = new SearchRequest("items");
        //添加请求体
        request.source().query(QueryBuilders.matchQuery("name","脱脂牛奶"));
        //发送请求
        SearchResponse search = client.search(request, RequestOptions.DEFAULT);
        System.out.println("总数 = " + search.getHits().getTotalHits().value);
        //解析请求结果
        SearchHit[] searchHits = search.getHits().getHits();
        for (SearchHit hit : searchHits) {
            ItemDoc doc = JSONUtil.toBean(hit.getSourceAsString(), ItemDoc.class);
            System.out.println("doc = " + doc);
        }
    }

    //测试Term
    @Test
    void testTerm() throws IOException {
        //创建请求
        SearchRequest request = new SearchRequest("items");
        //添加请求体
        request.source().query(QueryBuilders.termQuery("brand","葛兰纳诺"));
        //发送请求
        SearchResponse search = client.search(request, RequestOptions.DEFAULT);
        System.out.println("总数 = " + search.getHits().getTotalHits().value);
        //解析请求结果
        SearchHit[] searchHits = search.getHits().getHits();
        for (SearchHit hit : searchHits) {
            ItemDoc doc = JSONUtil.toBean(hit.getSourceAsString(), ItemDoc.class);
            System.out.println("doc = " + doc);
        }
    }

    //测试Bool
    @Test
    void testBool() throws IOException {
        //创建请求
        SearchRequest request = new SearchRequest("items");
        //添加请求体
        request.source().query(QueryBuilders.boolQuery()
                .must(QueryBuilders.matchQuery("name","脱脂牛奶"))
                .filter(QueryBuilders.matchQuery("brand","葛兰纳诺"))
                .filter(QueryBuilders.rangeQuery("price").lt(10000))
        );
        //发送请求
        SearchResponse search = client.search(request, RequestOptions.DEFAULT);
        System.out.println("总数 = " + search.getHits().getTotalHits().value);
        //解析请求结果
        SearchHit[] searchHits = search.getHits().getHits();
        for (SearchHit hit : searchHits) {
            ItemDoc doc = JSONUtil.toBean(hit.getSourceAsString(), ItemDoc.class);
            System.out.println("doc = " + doc);
        }
    }

    //大整合
    @Test
    void testDiff() throws IOException {
        int pageNum = 1, pageSize = 20;
        //创建请求
        SearchRequest request = new SearchRequest("items");
        //添加请求体
        request.source().query(QueryBuilders.boolQuery()
                .must(QueryBuilders.matchQuery("name","脱脂牛奶"))
                .filter(QueryBuilders.rangeQuery("price").lt(10000))
        );
        request.source().sort("price", SortOrder.DESC);
        request.source().from((pageNum-1)*pageSize).size(10);
        request.source().highlighter(
                SearchSourceBuilder.highlight()
                .field("name").preTags("<em>").postTags("</em>")
        );
        //发送请求
        SearchResponse search = client.search(request, RequestOptions.DEFAULT);
        System.out.println("总数 = " + search.getHits().getTotalHits().value);
        //解析请求结果
        SearchHit[] searchHits = search.getHits().getHits();
        for (SearchHit hit : searchHits) {
            HighlightField highlightField = hit.getHighlightFields().get("name");
            for (Text text : highlightField.getFragments()) {
                System.out.println("text = " + text.string());
            }
        }
    }

    @AfterEach
    void close() throws Exception {
        client.close();
    }

}
