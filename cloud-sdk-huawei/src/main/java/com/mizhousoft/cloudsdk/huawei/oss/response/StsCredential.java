package com.mizhousoft.cloudsdk.huawei.oss.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * IAM临时凭证
 *
 * 包含临时Access Key、Secret Key、安全令牌及过期时间。
 *
 * @version
 */
public class StsCredential
{
	/**
	 * 临时凭证过期时间，ISO 8601 UTC格式
	 */
	@JsonProperty("expires_at")
	private String expiresAt;

	/**
	 * 临时Access Key（AK）
	 */
	@JsonProperty("access")
	private String access;

	/**
	 * 临时Secret Key（SK）
	 */
	@JsonProperty("secret")
	private String secret;

	/**
	 * 安全令牌（securitytoken）
	 */
	@JsonProperty("securitytoken")
	private String securitytoken;

	/**
	 * 获取expiresAt
	 *
	 * @return
	 */
	public String getExpiresAt()
	{
		return expiresAt;
	}

	/**
	 * 设置expiresAt
	 *
	 * @param expiresAt
	 */
	public void setExpiresAt(String expiresAt)
	{
		this.expiresAt = expiresAt;
	}

	/**
	 * 获取access
	 *
	 * @return
	 */
	public String getAccess()
	{
		return access;
	}

	/**
	 * 设置access
	 *
	 * @param access
	 */
	public void setAccess(String access)
	{
		this.access = access;
	}

	/**
	 * 获取secret
	 *
	 * @return
	 */
	public String getSecret()
	{
		return secret;
	}

	/**
	 * 设置secret
	 *
	 * @param secret
	 */
	public void setSecret(String secret)
	{
		this.secret = secret;
	}

	/**
	 * 获取securitytoken
	 *
	 * @return
	 */
	public String getSecuritytoken()
	{
		return securitytoken;
	}

	/**
	 * 设置securitytoken
	 *
	 * @param securitytoken
	 */
	public void setSecuritytoken(String securitytoken)
	{
		this.securitytoken = securitytoken;
	}
}
