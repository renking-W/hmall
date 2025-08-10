package com.hmall.itemservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmall.common.exception.BizIllegalException;
import com.hmall.common.utils.BeanUtils;
import com.hmall.itemservice.domain.dto.ItemDTO;
import com.hmall.itemservice.domain.dto.OrderDetailDTO;
import com.hmall.itemservice.domain.po.Item;
import com.hmall.itemservice.mapper.ItemMapper;
import com.hmall.itemservice.service.IItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author 虎哥
 */
@Service
@RequiredArgsConstructor
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements IItemService {

    private final ItemMapper itemMapper;
    @Override
    public void deductStock(List<OrderDetailDTO> items) {
//        String sqlStatement = "com.hmall.mapper.ItemMapper.updateStock";
        boolean r = false;
        try {
//            r = executeBatch(items, (sqlSession, entity) -> sqlSession.update(sqlStatement, entity));
            r= itemMapper.updateStock(items.get(0));
        } catch (Exception e) {
            throw new BizIllegalException("更新库存异常，可能是库存不足!", e);
        }
        if (!r) {
            throw new BizIllegalException("库存不足！");
        }
    }

    @Override
    public List<ItemDTO> queryItemByIds(Collection<Long> ids) {
        return BeanUtils.copyList(listByIds(ids), ItemDTO.class);
    }
}
