package com.mizhousoft.cloudsdk.huawei.oss;

import com.mizhousoft.cloudsdk.oss.OSSProfile;

/**
 * 单个桶的华为OBS配置
 *
 * 在基础OSSProfile配置之外，补充OBS Endpoint、临时凭证委托、Path-Style及超时配置。
 *
 * @version
 */
public class HuaweiOSSProfile extends OSSProfile
{
	/**
	 * OBS Endpoint，如https://obs.cn-north-4.myhuaweicloud.com
	 */
	private String endpoint;

	/**
	 * IAM Endpoint，用于获取上传临时凭证
	 */
	private String stsEndpoint;

	/**
	 * IAM委托名称
	 */
	private String agencyName;

	/**
	 * 委托方账号ID，与domainName至少配置一个
	 */
	private String domainId;

	/**
	 * 委托方账号名，与domainId至少配置一个
	 */
	private String domainName;

	/**
	 * 兼容AliyunOSSProfile写法，可作为委托信息的备用来源
	 */
	private String roleArn;

	/**
	 * 委托会话名称，使用临时凭证时可选配置
	 */
	private String roleSessionName;

	/**
	 * 临时访问凭证的securitytoken
	 */
	private String securityToken;

	/**
	 * 是否使用Path-Style访问，默认使用桶域名访问
	 */
	private boolean pathStyle;

	/**
	 * 连接超时时间，单位毫秒
	 */
	private int connectTimeout = 10 * 1000;

	/**
	 * 请求超时时间，单位毫秒
	 */
	private int requestTimeout = 10 * 1000;

	/**
	 * 获取endpoint
	 *
	 * @return
	 */
	public String getEndpoint()
	{
		return endpoint;
	}

	/**
	 * 设置endpoint
	 *
	 * @param endpoint
	 */
	public void setEndpoint(String endpoint)
	{
		this.endpoint = endpoint;
	}

	/**
	 * 获取stsEndpoint
	 *
	 * @return
	 */
	public String getStsEndpoint()
	{
		return stsEndpoint;
	}

	/**
	 * 设置stsEndpoint
	 *
	 * @param stsEndpoint
	 */
	public void setStsEndpoint(String stsEndpoint)
	{
		this.stsEndpoint = stsEndpoint;
	}

	/**
	 * 获取agencyName
	 *
	 * @return
	 */
	public String getAgencyName()
	{
		return agencyName;
	}

	/**
	 * 设置agencyName
	 *
	 * @param agencyName
	 */
	public void setAgencyName(String agencyName)
	{
		this.agencyName = agencyName;
	}

	/**
	 * 获取domainId
	 *
	 * @return
	 */
	public String getDomainId()
	{
		return domainId;
	}

	/**
	 * 设置domainId
	 *
	 * @param domainId
	 */
	public void setDomainId(String domainId)
	{
		this.domainId = domainId;
	}

	/**
	 * 获取domainName
	 *
	 * @return
	 */
	public String getDomainName()
	{
		return domainName;
	}

	/**
	 * 设置domainName
	 *
	 * @param domainName
	 */
	public void setDomainName(String domainName)
	{
		this.domainName = domainName;
	}

	/**
	 * 获取roleArn
	 *
	 * @return
	 */
	public String getRoleArn()
	{
		return roleArn;
	}

	/**
	 * 设置roleArn
	 *
	 * @param roleArn
	 */
	public void setRoleArn(String roleArn)
	{
		this.roleArn = roleArn;
	}

	/**
	 * 获取roleSessionName
	 *
	 * @return
	 */
	public String getRoleSessionName()
	{
		return roleSessionName;
	}

	/**
	 * 设置roleSessionName
	 *
	 * @param roleSessionName
	 */
	public void setRoleSessionName(String roleSessionName)
	{
		this.roleSessionName = roleSessionName;
	}

	/**
	 * 获取securityToken
	 *
	 * @return
	 */
	public String getSecurityToken()
	{
		return securityToken;
	}

	/**
	 * 设置securityToken
	 *
	 * @param securityToken
	 */
	public void setSecurityToken(String securityToken)
	{
		this.securityToken = securityToken;
	}

	/**
	 * 获取pathStyle
	 *
	 * @return
	 */
	public boolean isPathStyle()
	{
		return pathStyle;
	}

	/**
	 * 设置pathStyle
	 *
	 * @param pathStyle
	 */
	public void setPathStyle(boolean pathStyle)
	{
		this.pathStyle = pathStyle;
	}

	/**
	 * 获取connectTimeout
	 *
	 * @return
	 */
	public int getConnectTimeout()
	{
		return connectTimeout;
	}

	/**
	 * 设置connectTimeout
	 *
	 * @param connectTimeout
	 */
	public void setConnectTimeout(int connectTimeout)
	{
		this.connectTimeout = connectTimeout;
	}

	/**
	 * 获取requestTimeout
	 *
	 * @return
	 */
	public int getRequestTimeout()
	{
		return requestTimeout;
	}

	/**
	 * 设置requestTimeout
	 *
	 * @param requestTimeout
	 */
	public void setRequestTimeout(int requestTimeout)
	{
		this.requestTimeout = requestTimeout;
	}
}
