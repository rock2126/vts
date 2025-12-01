package org.springblade.plugin.email.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.service.IEmailPlatFromService;
import org.springblade.plugin.email.vo.EmailPlatFromVO;
import org.springblade.plugin.email.wrapper.EmailPlatFromWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 平台发件人配置 控制器
 *
 * @author Ricky
 * @since 2020-02-23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/plat-from")
@Api(value = "平台发件人配置", tags = "平台发件人配置接口")
public class EmailPlatFromController extends BladeController {

    private IEmailPlatFromService senderService;

    /**
     * 详情
     */
    @GetMapping("/detail")
    @ApiOperationSupport(order = 1)
    @ApiOperation(value = "详情", notes = "传入sender")
    public R<EmailPlatFrom> detail(EmailPlatFrom emailPlatFrom) {
        EmailPlatFrom detail = senderService.getOne(Condition.getQueryWrapper(emailPlatFrom));
        return R.data(detail);
    }

    /**
     * 分页 平台发件人配置
     */
    @GetMapping("/list")
    @ApiOperationSupport(order = 2)
    @ApiOperation(value = "分页", notes = "传入sender")
    public R<IPage<EmailPlatFromVO>> list(EmailPlatFrom emailPlatFrom, Query query) {
        IPage<EmailPlatFrom> pages = senderService.page(Condition.getPage(query), Condition.getQueryWrapper(
			emailPlatFrom));
        return R.data(EmailPlatFromWrapper.build().pageVO(pages));
    }

    /**
     * 自定义分页 平台发件人配置
     */
    @GetMapping("/page")
    @ApiOperationSupport(order = 3)
    @ApiOperation(value = "分页", notes = "传入sender")
    public R<IPage<EmailPlatFromVO>> page(EmailPlatFromVO emailPlatFromVO, Query query) {
        IPage<EmailPlatFromVO> pages = senderService.selectSenderPage(Condition.getPage(query), emailPlatFromVO);
        return R.data(pages);
    }

    /**
     * 新增 平台发件人配置
     */
    @PostMapping("/save")
    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "新增", notes = "传入sender")
    public R save(@Valid @RequestBody EmailPlatFrom emailPlatFrom) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
        return R.status(senderService.save(emailPlatFrom));
    }

    /**
     * 修改 平台发件人配置
     */
    @PostMapping("/update")
    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "修改", notes = "传入sender")
    public R update(@Valid @RequestBody EmailPlatFrom emailPlatFrom) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
    	return R.status(senderService.updateById(emailPlatFrom));
    }

    /**
     * 新增或修改 平台发件人配置
     */
    @PostMapping("/submit")
    @ApiOperationSupport(order = 6)
    @ApiOperation(value = "新增或修改", notes = "传入sender")
    public R submit(@Valid @RequestBody EmailPlatFrom emailPlatFrom) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
        return R.status(senderService.saveOrUpdate(emailPlatFrom));
    }

    /**
     * 删除 平台发件人配置
     */
    @PostMapping("/remove")
    @ApiOperationSupport(order = 7)
    @ApiOperation(value = "逻辑删除", notes = "传入ids")
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
        return R.status(senderService.deleteLogic(Func.toLongList(ids)));
    }

    /**
     * 下拉数据源
     */
    @GetMapping("/select")
    @ApiOperationSupport(order = 8)
    @ApiOperation(value = "下拉数据源")
    public R<List<EmailPlatFrom>> select() {
        List<EmailPlatFrom> list = senderService.list();
        return R.data(list);
    }

    /**
     * 复制
     */
    @PostMapping("/copy")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "复制", notes = "传入id")
    public R copy(@ApiParam(value = "主键", required = true) @RequestParam Long id) {
        EmailPlatFrom emailPlatFrom = senderService.getById(id);
        emailPlatFrom.setId(null);
        emailPlatFrom.setEmailName(emailPlatFrom.getEmailName() + "-copy");
        return R.status(senderService.save(emailPlatFrom));
    }

    /**
     * 启用
     */
    @PostMapping("/enable")
    @ApiOperationSupport(order = 10)
    @ApiOperation(value = "配置启用", notes = "传入id")
    public R enable(@ApiParam(value = "主键", required = true) @RequestParam Long id) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
        return R.status(senderService.enable(id));
    }

}
