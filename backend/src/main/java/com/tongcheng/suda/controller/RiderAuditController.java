package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.PageResult;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.dto.RiderAuditDTO;
import com.tongcheng.suda.dto.RiderAuditQueryDTO;
import com.tongcheng.suda.service.RiderAuditService;
import com.tongcheng.suda.vo.RiderAuditVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端骑手审核接口（A16、A17）。
 */
@RestController
@RequestMapping("/admin/riders")
public class RiderAuditController {

    private final RiderAuditService riderAuditService;

    public RiderAuditController(RiderAuditService riderAuditService) {
        this.riderAuditService = riderAuditService;
    }

    @GetMapping
    public Result<PageResult<RiderAuditVO>> page(RiderAuditQueryDTO query) {
        return Result.success(riderAuditService.page(query));
    }

    @PostMapping("/{userId}/audit")
    public Result<Void> audit(@PathVariable Long userId, @Valid @RequestBody RiderAuditDTO dto) {
        riderAuditService.audit(userId, dto);
        return Result.success();
    }
}
