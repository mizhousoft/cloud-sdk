package com.mizhousoft.cloudsdk.huawei.oss.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * IAM临时凭证响应
 *
 * 对应IAM创建临时访问密钥接口的响应结构。
 *
 * @version
 */
public class StsResponse
{
	/**
	 * 临时凭证信息
	 */
	@JsonProperty("credential")
	private StsCredential credential;

	/**
	 * 获取credential
	 *
	 * @return
	 */
	public StsCredential getCredential()
	{
		return credential;
	}

	/**
	 * 设置credential
	 *
	 * @param credential
	 */
	public void setCredential(StsCredential credential)
	{
		this.credential = credential;
	}
}
