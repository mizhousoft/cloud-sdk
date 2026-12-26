package com.mizhousoft.huawei.boot.oss.configuration;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mizhousoft.cloudsdk.CloudSDKException;
import com.mizhousoft.cloudsdk.cdn.CDNProfile;
import com.mizhousoft.cloudsdk.huawei.oss.HuaweiOSSClient;
import com.mizhousoft.cloudsdk.huawei.oss.HuaweiOSSProfile;
import com.mizhousoft.cloudsdk.oss.OSSClient;
import com.mizhousoft.huawei.boot.oss.properties.OSSProfileListProperties;
import com.mizhousoft.huawei.boot.oss.properties.OSSProfileProperties;

/**
 * HuaweiOSSConfiguration
 *
 * @version
 */
@Configuration
@ConditionalOnProperty(prefix = "huawei.oss", name = "list[0].access-key")
public class HuaweiOSSConfiguration
{
	@Autowired
	private OSSProfileListProperties listProperties;

	@Bean(destroyMethod = "destroy")
	public OSSClient getOSSClient() throws CloudSDKException
	{
		HuaweiOSSClient ossClient = new HuaweiOSSClient();

		List<OSSProfileProperties> list = listProperties.getList();
		if (null != list)
		{
			for (OSSProfileProperties item : list)
			{
				if (StringUtils.isBlank(item.getIdentifier()))
				{
					throw new CloudSDKException("OSS identifier is null.");
				}

				HuaweiOSSProfile ossProfile = buildOSSProfile(item);

				if (StringUtils.isNotBlank(item.getCdnEndpoint()))
				{
					CDNProfile cdnProfile = buildCDNProfile(item);

					ossClient.addBucketService(item.getIdentifier(), ossProfile, cdnProfile);
				}
				else
				{
					ossClient.addBucketService(item.getIdentifier(), ossProfile);
				}
			}
		}

		return ossClient;
	}

	/**
	 * 构建华为OBS配置
	 *
	 * @param item
	 * @return
	 */
	private HuaweiOSSProfile buildOSSProfile(OSSProfileProperties item)
	{
		HuaweiOSSProfile ossProfile = new HuaweiOSSProfile();
		ossProfile.setBucketName(item.getBucketName());
		ossProfile.setAccessKey(item.getAccessKey());
		ossProfile.setSecretKey(item.getSecretKey());
		ossProfile.setRegion(item.getRegion());
		ossProfile.setEndpoint(item.getOssEndpoint());
		ossProfile.setStsEndpoint(item.getStsEndpoint());
		ossProfile.setAgencyName(item.getAgencyName());
		ossProfile.setDomainId(item.getDomainId());
		ossProfile.setDomainName(item.getDomainName());
		ossProfile.setRoleArn(item.getRoleArn());
		ossProfile.setRoleSessionName(item.getRoleSessionName());
		ossProfile.setSecurityToken(item.getSecurityToken());
		ossProfile.setPathStyle(item.isPathStyle());

		if (item.getConnectTimeout() > 0)
		{
			ossProfile.setConnectTimeout(item.getConnectTimeout());
		}
		if (item.getRequestTimeout() > 0)
		{
			ossProfile.setRequestTimeout(item.getRequestTimeout());
		}

		return ossProfile;
	}

	/**
	 * 构建CDN配置
	 *
	 * @param item
	 * @return
	 */
	private CDNProfile buildCDNProfile(OSSProfileProperties item)
	{
		CDNProfile cdnProfile = new CDNProfile();
		cdnProfile.setEndpoint(item.getCdnEndpoint());
		cdnProfile.setAuthzEnable(StringUtils.isNotBlank(item.getCdnSecretKey()));
		cdnProfile.setAuthzMode(item.getCdnAuthzMode());
		cdnProfile.setSecretKey(item.getCdnSecretKey());

		return cdnProfile;
	}
}
