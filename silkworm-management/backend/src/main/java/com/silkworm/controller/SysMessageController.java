package com.silkworm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.silkworm.common.PageQuery;
import com.silkworm.common.PageResult;
import com.silkworm.common.Result;
import com.silkworm.entity.SysMessage;
import com.silkworm.service.SysMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "消息通知管理")
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class SysMessageController {
    
    private final SysMessageService sysMessageService;
    
    @Operation(summary = "分页查询消息列表")
    @GetMapping("/page")
    public Result<PageResult<SysMessage>> page(PageQuery query,
            @RequestParam(required = false) String messageType,
            @RequestParam(required = false) String status) {
        Page<SysMessage> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(SysMessage::getTitle, query.getKeyword())
                    .or().like(SysMessage::getContent, query.getKeyword()));
        }
        if (messageType != null && !messageType.isEmpty()) {
            wrapper.eq(SysMessage::getMessageType, messageType);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(SysMessage::getStatus, status);
        }
        wrapper.orderByDesc(SysMessage::getCreateTime);
        sysMessageService.page(page, wrapper);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords(), 
                (long) query.getPageNum(), (long) query.getPageSize()));
    }
    
    @Operation(summary = "获取消息详情")
    @GetMapping("/{id}")
    public Result<SysMessage> getById(@PathVariable Long id) {
        return Result.success(sysMessageService.getById(id));
    }
    
    @Operation(summary = "发送消息")
    @PostMapping("/send")
    public Result<Void> sendMessage(@RequestBody SysMessage message) {
        sysMessageService.sendMessage(message);
        return Result.success();
    }
    
    @Operation(summary = "新增消息")
    @PostMapping
    public Result<Void> add(@RequestBody SysMessage message) {
        sysMessageService.save(message);
        return Result.success();
    }
    
    @Operation(summary = "修改消息")
    @PutMapping
    public Result<Void> update(@RequestBody SysMessage message) {
        sysMessageService.updateById(message);
        return Result.success();
    }
    
    @Operation(summary = "删除消息")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMessageService.removeById(id);
        return Result.success();
    }
}
