package com.hmall.itemservice.SearchEnginTest;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmall.itemservice.domain.po.Item;
import com.hmall.itemservice.domain.po.ItemDoc;
import com.hmall.itemservice.service.IItemService;
import org.apache.http.HttpHost;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@SpringBootTest(properties = "spring.profiles.active=local")
public class ElasticDocTest {

    private RestHighLevelClient client;

    @Autowired
    private IItemService itemService;

    @BeforeEach
    void init() {
        client = new RestHighLevelClient(RestClient.builder(
                HttpHost.create("http://192.168.8.4:9200")
        ));
    }
    //测试添加文档
    @Test
    void testInsertDoc() throws IOException {
        //查询数据
        Item item = itemService.getById(317578L);
        //转化数据
        ItemDoc itemDoc = BeanUtil.copyProperties(item, ItemDoc.class);
        //创建请求
        IndexRequest request = new IndexRequest("items").id("1");
        //添加请求体
        request.source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON);
        //发送请求
        client.index(request, RequestOptions.DEFAULT);
    }
    //测试删除文档
    @Test
    void testDeleteDoc() throws IOException {
        //创建删除请求
        DeleteRequest request = new DeleteRequest("items").id("1");
        //发送请求
        client.delete(request, RequestOptions.DEFAULT);
    }

    //测试修改文档
    @Test
    void testUpdateDoc() throws IOException {
        //创建修改请求
        UpdateRequest request = new UpdateRequest("items","1");
        //添加修改内容
        request.doc(
                "commentCount",5,
                "sold",500
        );
        //发送请求
        client.update(request, RequestOptions.DEFAULT);
    }

    //测试获取文档
    @Test
    void testGetDoc() throws IOException {
        //创建请求
        GetRequest request = new GetRequest("items").id("1");
        //添加请求体
//        request.source(JSONUtil.toJsonStr(itemDoc), XContentType.JSON);
        //发送请求
        GetResponse response = client.get(request, RequestOptions.DEFAULT);
        //解析结果
        String source = response.getSourceAsString();
        ItemDoc doc = JSONUtil.toBean(source, ItemDoc.class);
        System.out.println(doc);
    }

    //批处理
    @Test
    void testBulk() throws Exception{
        int pageSize = 1000, pageNum = 1;
        while(true)
        {
            //查询数据
            List<Item> itemList = itemService.lambdaQuery().eq(Item::getStatus, 1).page(new Page<>(pageNum, pageSize)).getRecords();
            List<ItemDoc> itemDocList = BeanUtil.copyToList(itemList, ItemDoc.class);
            if(itemList.isEmpty()) return;
            //创建请求
            BulkRequest request = new BulkRequest();
            //添加请求体
            for (ItemDoc doc : itemDocList) {
                request.add(new IndexRequest("items").id(doc.getId().toString())
                        .source(JSONUtil.toJsonStr(doc), XContentType.JSON));
            }
            //发请求
            client.bulk(request, RequestOptions.DEFAULT);
            pageNum++;
        }
    }

    @AfterEach
    void close() throws IOException {
        if(client!=null)
        {
            this.client.close();
        }
    }

}
