package com.mizhousoft.cloudsdk.huawei.cdn.sign;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * TypeB CDN URL签名器
 *
 * @version
 */
public final class TypeBUrlSigner implements CDNUrlSigner
{
	public static final String AUTHZ_MODE = "TypeB";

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
		String data = secretKey + expireTime + path;
		String sign = DigestUtils.md5Hex(data);

		return endpoint + "/" + expireTime + "/" + sign + path;
	}
}
