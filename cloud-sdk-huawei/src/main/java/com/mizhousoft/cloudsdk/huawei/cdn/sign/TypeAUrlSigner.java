package com.mizhousoft.cloudsdk.huawei.cdn.sign;

import org.apache.commons.codec.digest.DigestUtils;

import com.mizhousoft.commons.crypto.generator.RandomGenerator;

/**
 * TypeA CDN URL签名器
 *
 * @version
 */
public final class TypeAUrlSigner implements CDNUrlSigner
{
	public static final String AUTHZ_MODE = "TypeA";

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
		String rand = RandomGenerator.genHexString(5, true);
		String data = path + "-" + expireTime + "-" + rand + "-" + uid + "-" + secretKey;
		String sign = DigestUtils.md5Hex(data);

		String authKey = expireTime + "-" + rand + "-" + uid + "-" + sign;
		return endpoint + path + "?auth_key=" + authKey;
	}
}
