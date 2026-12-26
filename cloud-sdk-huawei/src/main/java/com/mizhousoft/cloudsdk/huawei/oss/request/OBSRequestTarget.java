package com.mizhousoft.cloudsdk.huawei.oss.request;

import java.net.URI;

/**
 * OBS请求目标
 *
 * 封装OBS请求地址和Host请求头。
 *
 * @version
 */
public final class OBSRequestTarget
{
	/**
	 * 请求地址
	 */
	private URI uri;

	/**
	 * Host请求头
	 */
	private String host;

	/**
	 * 构造函数
	 *
	 * @param uri 请求地址
	 * @param host Host请求头
	 */
	public OBSRequestTarget(URI uri, String host)
	{
		this.uri = uri;
		this.host = host;
	}

	/**
	 * 获取uri
	 *
	 * @return
	 */
	public URI getUri()
	{
		return uri;
	}

	/**
	 * 设置uri
	 *
	 * @param uri
	 */
	public void setUri(URI uri)
	{
		this.uri = uri;
	}

	/**
	 * 获取host
	 *
	 * @return
	 */
	public String getHost()
	{
		return host;
	}

	/**
	 * 设置host
	 *
	 * @param host
	 */
	public void setHost(String host)
	{
		this.host = host;
	}
}
