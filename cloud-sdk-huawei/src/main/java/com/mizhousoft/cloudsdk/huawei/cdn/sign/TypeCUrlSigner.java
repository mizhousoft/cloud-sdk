package com.mizhousoft.cloudsdk.huawei.cdn.sign;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * TypeC CDN URL签名器
 *
 * @version
 */
public final class TypeCUrlSigner implements CDNUrlSigner
{
	public static final String AUTHZ_MODE = "TypeC";

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String getAuthzMode()
	{
		return AUTHZ_MODE;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String sign(String endpoint, String path, long uid, String expireTime, String secretKey)
	{
		String data = secretKey + path + expireTime;
		String sign = DigestUtils.md5Hex(data);

		return endpoint + "/" + sign + "/" + expireTime + path;
	}
}
