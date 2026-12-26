package com.mizhousoft.cloudsdk.huawei.oss;

import org.apache.commons.lang3.StringUtils;

import com.mizhousoft.cloudsdk.CloudSDKException;

/**
 * 华为OBS客户端构建器
 *
 * @version
 */
public abstract class HuaweiOBSClientBuilder
{
	/**
	 * 构建客户端
	 *
	 * @param profile
	 * @return
	 * @throws CloudSDKException
	 */
	public static HuaweiOBSClient build(HuaweiOSSProfile profile) throws CloudSDKException
	{
		validate(profile);

		return new HuaweiOBSClient(profile);
	}

	/**
	 * 校验配置
	 *
	 * @param profile
	 * @throws CloudSDKException
	 */
	public static void validate(HuaweiOSSProfile profile) throws CloudSDKException
	{
		if (null == profile)
		{
			throw new CloudSDKException("HuaweiOSSProfile is null.");
		}

		if (StringUtils.isBlank(profile.getAccessKey()))
		{
			throw new CloudSDKException("OBS access key is null.");
		}

		if (StringUtils.isBlank(profile.getSecretKey()))
		{
			throw new CloudSDKException("OBS secret key is null.");
		}

		if (StringUtils.isBlank(profile.getEndpoint()))
		{
			throw new CloudSDKException("OBS endpoint is null.");
		}
	}
}
