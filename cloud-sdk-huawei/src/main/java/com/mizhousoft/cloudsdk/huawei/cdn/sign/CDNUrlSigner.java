package com.mizhousoft.cloudsdk.huawei.cdn.sign;

/**
 * CDN URL签名器
 *
 * @version
 */
public interface CDNUrlSigner
{
	/**
	 * 获取鉴权类型
	 *
	 * @return 鉴权类型
	 */
	String getAuthzMode();

	/**
	 * 生成签名URL
	 *
	 * @param endpoint CDN Endpoint
	 * @param path 资源路径
	 * @param uid 用户ID
	 * @param expireTime 过期时间，Unix秒时间戳
	 * @param secretKey 鉴权密钥
	 * @return 签名URL
	 */
	String sign(String endpoint, String path, long uid, String expireTime, String secretKey);
}
