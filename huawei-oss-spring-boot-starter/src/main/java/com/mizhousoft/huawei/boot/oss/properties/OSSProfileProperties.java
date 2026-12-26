package com.mizhousoft.huawei.boot.oss.properties;

import org.springframework.stereotype.Component;

/**
 * 华为OBS配置
 *
 * @version
 */
@Component
public class OSSProfileProperties
{
	/**
	 * identifier
	 */
	private volatile String identifier;

	/**
	 * 桶名
	 */
	private volatile String bucketName;

	/**
	 * 访问KEY
	 */
	private volatile String accessKey;

	/**
	 * 访问密钥
	 */
	private volatile String secretKey;

	/**
	 * 区域
	 */
	private volatile String region;

	/**
	 * OBS Endpoint
	 */
	private volatile String ossEndpoint;

	/**
	 * IAM Endpoint
	 */
	private volatile String stsEndpoint;

	/**
	 * 委托名称
	 */
	private volatile String agencyName;

	/**
	 * 委托方账号ID
	 */
	private volatile String domainId;

	/**
	 * 委托方账号名
	 */
	private volatile String domainName;

	/**
	 * 兼容配置项，可作为委托信息的备用来源
	 */
	private volatile String roleArn;

	/**
	 * 委托会话名称
	 */
	private volatile String roleSessionName;

	/**
	 * 临时访问凭证的securitytoken
	 */
	private volatile String securityToken;

	/**
	 * 是否使用Path-Style访问
	 */
	private volatile boolean pathStyle;

	/**
	 * 连接超时时间，单位毫秒
	 */
	private volatile int connectTimeout = 30 * 1000;

	/**
	 * 请求超时时间，单位毫秒
	 */
	private volatile int requestTimeout = 120 * 1000;

	/**
	 * CDN Endpoint
	 */
	private volatile String cdnEndpoint;

	/**
	 * CDN鉴权模式
	 */
	private volatile String cdnAuthzMode;

	/**
	 * CDN密钥
	 */
	private volatile String cdnSecretKey;

	/**
	 * 获取identifier
	 * 
	 * @return
	 */
	public String getIdentifier()
	{
		return identifier;
	}

	/**
	 * 设置identifier
	 * 
	 * @param identifier
	 */
	public void setIdentifier(String identifier)
	{
		this.identifier = identifier;
	}

	/**
	 * 获取bucketName
	 * 
	 * @return
	 */
	public String getBucketName()
	{
		return bucketName;
	}

	/**
	 * 设置bucketName
	 * 
	 * @param bucketName
	 */
	public void setBucketName(String bucketName)
	{
		this.bucketName = bucketName;
	}

	/**
	 * 获取accessKey
	 * 
	 * @return
	 */
	public String getAccessKey()
	{
		return accessKey;
	}

	/**
	 * 设置accessKey
	 * 
	 * @param accessKey
	 */
	public void setAccessKey(String accessKey)
	{
		this.accessKey = accessKey;
	}

	/**
	 * 获取secretKey
	 * 
	 * @return
	 */
	public String getSecretKey()
	{
		return secretKey;
	}

	/**
	 * 设置secretKey
	 * 
	 * @param secretKey
	 */
	public void setSecretKey(String secretKey)
	{
		this.secretKey = secretKey;
	}

	/**
	 * 获取region
	 * 
	 * @return
	 */
	public String getRegion()
	{
		return region;
	}

	/**
	 * 设置region
	 * 
	 * @param region
	 */
	public void setRegion(String region)
	{
		this.region = region;
	}

	/**
	 * 获取ossEndpoint
	 * 
	 * @return
	 */
	public String getOssEndpoint()
	{
		return ossEndpoint;
	}

	/**
	 * 设置ossEndpoint
	 * 
	 * @param ossEndpoint
	 */
	public void setOssEndpoint(String ossEndpoint)
	{
		this.ossEndpoint = ossEndpoint;
	}

	/**
	 * 获取endpoint
	 * 
	 * @return
	 */
	public String getEndpoint()
	{
		return ossEndpoint;
	}

	/**
	 * 设置endpoint
	 * 
	 * @param endpoint
	 */
	public void setEndpoint(String endpoint)
	{
		this.ossEndpoint = endpoint;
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

	/**
	 * 获取cdnEndpoint
	 * 
	 * @return
	 */
	public String getCdnEndpoint()
	{
		return cdnEndpoint;
	}

	/**
	 * 设置cdnEndpoint
	 * 
	 * @param cdnEndpoint
	 */
	public void setCdnEndpoint(String cdnEndpoint)
	{
		this.cdnEndpoint = cdnEndpoint;
	}

	/**
	 * 获取cdnAuthzMode
	 * 
	 * @return
	 */
	public String getCdnAuthzMode()
	{
		return cdnAuthzMode;
	}

	/**
	 * 设置cdnAuthzMode
	 * 
	 * @param cdnAuthzMode
	 */
	public void setCdnAuthzMode(String cdnAuthzMode)
	{
		this.cdnAuthzMode = cdnAuthzMode;
	}

	/**
	 * 获取cdnSecretKey
	 * 
	 * @return
	 */
	public String getCdnSecretKey()
	{
		return cdnSecretKey;
	}

	/**
	 * 设置cdnSecretKey
	 * 
	 * @param cdnSecretKey
	 */
	public void setCdnSecretKey(String cdnSecretKey)
	{
		this.cdnSecretKey = cdnSecretKey;
	}
}
