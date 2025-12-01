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
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.service.IEmailPlatAddressService;
import org.springblade.plugin.email.vo.EmailPlatAddressVO;
import org.springblade.plugin.email.wrapper.EmailPlatAddressWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 平台收件人配置 控制器
 *
 * @author Ricky
 * @since 2020-02-28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/plat-address")
@Api(value = "平台收件人配置", tags = "平台收件人配置接口")
public class EmailPlatAddressController extends BladeController {

    private IEmailPlatAddressService receiverService;

    /**
     * 详情
     */
    @GetMapping("/detail")
    @ApiOperationSupport(order = 1)
    @ApiOperation(value = "详情", notes = "传入emailPlatAddress")
    public R<EmailPlatAddressVO> detail(EmailPlatAddress emailPlatAddress) {
        EmailPlatAddress detail = receiverService.getOne(Condition.getQueryWrapper(emailPlatAddress));
        return R.data(EmailPlatAddressWrapper.build().entityVO(detail));
    }

    /**
     * 分页 平台收件人配置
     */
    @GetMapping("/list")
    @ApiOperationSupport(order = 2)
    @ApiOperation(value = "分页", notes = "传入emailPlatAddress")
    public R<IPage<EmailPlatAddressVO>> list(EmailPlatAddress emailPlatAddress, Query query) {
        IPage<EmailPlatAddress> pages = receiverService.page(Condition.getPage(query), Condition.getQueryWrapper(
				emailPlatAddress));
        return R.data(EmailPlatAddressWrapper.build().pageVO(pages));
    }

    /**
     * 自定义分页 平台收件人配置
     */
    @GetMapping("/page")
    @ApiOperationSupport(order = 3)
    @ApiOperation(value = "分页", notes = "传入emailPlatAddress")
    public R<IPage<EmailPlatAddressVO>> page(EmailPlatAddressVO emailPlatAddressVO, Query query) {
        IPage<EmailPlatAddressVO> pages = receiverService.selectReceiverPage(Condition.getPage(query), emailPlatAddressVO);
        return R.data(pages);
    }

    /**
     * 新增 平台收件人配置
     */
    @PostMapping("/save")
    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "新增", notes = "传入emailPlatAddress")
    public R save(@Valid @RequestBody EmailPlatAddress emailPlatAddress) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		emailPlatAddress.setGroupElement(Func.join(emailPlatAddress.getGroupElements()));
        return R.status(receiverService.save(emailPlatAddress));
    }

    /**
     * 修改 平台收件人配置
     */
    @PostMapping("/update")
    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "修改", notes = "传入emailPlatAddress")
    public R update(@Valid @RequestBody EmailPlatAddress emailPlatAddress) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(receiverService.updateById(emailPlatAddress));
    }

    /**
     * 新增或修改 平台收件人配置
     */
    @PostMapping("/submit")
    @ApiOperationSupport(order = 6)
    @ApiOperation(value = "新增或修改", notes = "传入emailPlatAddress")
    public R submit(@Valid @RequestBody EmailPlatAddress emailPlatAddress) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		emailPlatAddress.setGroupElement(Func.join(emailPlatAddress.getGroupElements()));
        return R.status(receiverService.saveOrUpdate(emailPlatAddress));
    }

    /**
     * 删除 平台收件人配置
     */
    @PostMapping("/remove")
    @ApiOperationSupport(order = 7)
    @ApiOperation(value = "逻辑删除", notes = "传入ids")
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
        return R.status(receiverService.deleteLogic(Func.toLongList(ids)));
    }

    /**
     * 下拉数据源
     */
    @GetMapping("/select")
    @ApiOperationSupport(order = 8)
    @ApiOperation(value = "下拉数据源")
    public R<List<EmailPlatAddress>> select() {
        List<EmailPlatAddress> list = receiverService.list();
        return R.data(list);
    }

}
