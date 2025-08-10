package com.hmall.api.fallback;

import com.hmall.api.client.CartClient;
import org.springframework.cloud.openfeign.FallbackFactory;

import java.util.Collection;

public class CartClientFallBack implements FallbackFactory<CartClient> {
    @Override
    public CartClient create(Throwable cause) {
        return new CartClient() {
            @Override
            public void removeByItemIds(Collection<Long> ids) {
                throw new RuntimeException("删除购物车失败，请稍后再试！");
            }
        };
    }
}
