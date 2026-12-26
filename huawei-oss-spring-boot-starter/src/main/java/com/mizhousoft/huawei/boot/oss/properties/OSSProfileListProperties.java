package com.mizhousoft.huawei.boot.oss.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 华为OBS配置列表
 *
 * 绑定配置前缀huawei.oss。
 *
 * @version
 */
@Component
@ConfigurationProperties(prefix = "huawei.oss")
public class OSSProfileListProperties
{
	/**
	 * OBS配置列表，每个元素对应一个桶及其访问凭证、委托和CDN配置
	 */
	private List<OSSProfileProperties> list;

	/**
	 * 获取OBS配置列表
	 * 
	 * @return OBS配置列表
	 */
	public List<OSSProfileProperties> getList()
	{
		return list;
	}

	/**
	 * 设置OBS配置列表
	 * 
	 * @param list OBS配置列表
	 */
	public void setList(List<OSSProfileProperties> list)
	{
		this.list = list;
	}
}
