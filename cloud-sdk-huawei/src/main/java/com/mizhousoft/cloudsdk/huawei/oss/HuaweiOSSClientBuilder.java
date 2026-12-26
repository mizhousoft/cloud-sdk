package com.mizhousoft.cloudsdk.huawei.oss;

import com.mizhousoft.cloudsdk.CloudSDKException;

/**
 * 华为OSS客户端构建器
 *
 * @version
 */
public abstract class HuaweiOSSClientBuilder
{
	/**
	 * 构建OBS协议客户端
	 *
	 * @param profile
	 * @return
	 * @throws CloudSDKException
	 */
	public static HuaweiOBSClient build(HuaweiOSSProfile profile) throws CloudSDKException
	{
		return HuaweiOBSClientBuilder.build(profile);
	}

	/**
	 * 校验配置
	 *
	 * @param profile
	 * @throws CloudSDKException
	 */
	public static void validate(HuaweiOSSProfile profile) throws CloudSDKException
	{
		HuaweiOBSClientBuilder.validate(profile);
	}
}
