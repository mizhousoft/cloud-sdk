package com.mizhousoft.cloudsdk.huawei.cdn;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mizhousoft.cloudsdk.cdn.CDNProfile;
import com.mizhousoft.cloudsdk.cdn.CDNSignService;
import com.mizhousoft.cloudsdk.huawei.cdn.sign.CDNUrlSigner;
import com.mizhousoft.cloudsdk.huawei.cdn.sign.TypeAUrlSigner;
import com.mizhousoft.cloudsdk.huawei.cdn.sign.TypeBUrlSigner;
import com.mizhousoft.cloudsdk.huawei.cdn.sign.TypeCUrlSigner;
import com.mizhousoft.cloudsdk.huawei.cdn.sign.TypeDUrlSigner;

/**
 * 华为云CDN签名服务
 *
 * @version
 */
public class HuaweiCDNSignServiceImpl implements CDNSignService
{
	private static final Logger LOG = LoggerFactory.getLogger(HuaweiCDNSignServiceImpl.class);

	private static final Map<String, CDNUrlSigner> URL_SIGNER_MAP = Map.of(TypeAUrlSigner.AUTHZ_MODE,
	        new TypeAUrlSigner(),
	        TypeBUrlSigner.AUTHZ_MODE,
	        new TypeBUrlSigner(),
	        TypeCUrlSigner.AUTHZ_MODE,
	        new TypeCUrlSigner(),
	        TypeDUrlSigner.AUTHZ_MODE,
	        new TypeDUrlSigner());

	/**
	 * CDN配置
	 */
	private CDNProfile profile;

	/**
	 * 构造函数
	 *
	 * @param profile CDN配置
	 */
	public HuaweiCDNSignServiceImpl(CDNProfile profile)
	{
		String endpoint = profile.getEndpoint();
		if (Strings.CS.endsWith(endpoint, "/"))
		{
			endpoint = endpoint.substring(0, endpoint.length() - 1);
			profile.setEndpoint(endpoint);

			LOG.info("Remove cdn endpoint {} last char /.", endpoint);
		}

		if (StringUtils.isBlank(profile.getSecretKey()))
		{
			profile.setAuthzEnable(false);
			profile.setAuthzMode(null);
		}

		this.profile = profile;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String signUrl(String path, long uid, long signExpiredMs)
	{
		if (!Strings.CS.startsWith(path, "/"))
		{
			path = '/' + path;
		}

		String url = null;
		if (profile.isAuthzEnable())
		{
			String expireTime = (System.currentTimeMillis() + signExpiredMs) / 1000 + "";
			CDNUrlSigner urlSigner = getUrlSigner(profile.getAuthzMode());
			if (null != urlSigner)
			{
				url = urlSigner.sign(profile.getEndpoint(), path, uid, expireTime, profile.getSecretKey());
			}
		}
		else
		{
			url = profile.getEndpoint() + path;
		}

		return url;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String getEndpoint()
	{
		return profile.getEndpoint();
	}

	/**
	 * 获取URL签名器
	 *
	 * @param authzMode 鉴权类型
	 * @return URL签名器，不支持的类型返回null
	 */
	private CDNUrlSigner getUrlSigner(String authzMode)
	{
		if (StringUtils.isBlank(authzMode))
		{
			return null;
		}

		CDNUrlSigner urlSigner = URL_SIGNER_MAP.get(authzMode);
		if (null == urlSigner)
		{
			LOG.warn("CDN authz mode {} is not supported.", authzMode);
		}

		return urlSigner;
	}
}
