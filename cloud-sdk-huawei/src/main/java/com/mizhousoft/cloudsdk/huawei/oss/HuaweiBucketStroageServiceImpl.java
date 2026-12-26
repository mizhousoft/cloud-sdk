package com.mizhousoft.cloudsdk.huawei.oss;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mizhousoft.cloudsdk.CloudSDKException;
import com.mizhousoft.cloudsdk.cdn.CDNProfile;
import com.mizhousoft.cloudsdk.cdn.CDNSignService;
import com.mizhousoft.cloudsdk.huawei.cdn.HuaweiCDNSignServiceImpl;
import com.mizhousoft.cloudsdk.oss.Bucket;
import com.mizhousoft.cloudsdk.oss.BucketStroageService;
import com.mizhousoft.cloudsdk.oss.ObjectStorageService;

/**
 * 华为OBS桶存储服务
 *
 * 维护单个OBS桶的协议客户端、对象存储服务和可选CDN签名服务。
 *
 * @version
 */
public class HuaweiBucketStroageServiceImpl implements BucketStroageService
{
	private static final Logger LOG = LoggerFactory.getLogger(HuaweiBucketStroageServiceImpl.class);

	/**
	 * 对象存储服务
	 */
	protected ObjectStorageService objectStorageService;

	/**
	 * CDN签名服务
	 */
	protected CDNSignService cdnSignService;

	/**
	 * 华为OBS协议客户端
	 */
	private HuaweiOBSClient obsClient;

	/**
	 * 华为OBS配置
	 */
	private HuaweiOSSProfile ossProfile;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Bucket getBucket()
	{
		return new Bucket(ossProfile.getBucketName(), ossProfile.getRegion());
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String getRegion()
	{
		return ossProfile.getRegion();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String getAccessKey()
	{
		return ossProfile.getAccessKey();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean doesBucketExist(String bucketName) throws CloudSDKException
	{
		return obsClient.doesBucketExist(bucketName);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ObjectStorageService getObjectStorageService()
	{
		return objectStorageService;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public CDNSignService getCDNSignService()
	{
		return cdnSignService;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void destroy()
	{
		if (null != obsClient)
		{
			obsClient.close();
		}
	}

	/**
	 * 初始化OBS桶存储服务
	 *
	 * @param ossProfile 华为OBS配置
	 * @param cdnProfile CDN配置，可为空
	 * @throws CloudSDKException 初始化失败
	 */
	public void init(HuaweiOSSProfile ossProfile, CDNProfile cdnProfile) throws CloudSDKException
	{
		if (null == ossProfile || null == ossProfile.getBucketName())
		{
			throw new CloudSDKException("Bucket name is null.");
		}

		this.ossProfile = ossProfile;
		this.obsClient = HuaweiOBSClientBuilder.build(ossProfile);
		this.objectStorageService = new HuaweiObjectStorageServiceImpl(obsClient, ossProfile);

		if (null != cdnProfile)
		{
			this.cdnSignService = new HuaweiCDNSignServiceImpl(cdnProfile);
		}

		LOG.info("Init {} obs client successfully.", ossProfile.getBucketName());
	}

	/**
	 * 初始化OBS桶存储服务，兼容参考实现签名
	 *
	 * @param bucketName 桶名，配置中未指定桶名时使用
	 * @param ossProfile 华为OBS配置
	 * @param cdnProfile CDN配置，可为空
	 * @throws CloudSDKException 初始化失败
	 */
	public void init(String bucketName, HuaweiOSSProfile ossProfile, CDNProfile cdnProfile) throws CloudSDKException
	{
		if (null != ossProfile && null == ossProfile.getBucketName())
		{
			ossProfile.setBucketName(bucketName);
		}

		init(ossProfile, cdnProfile);
	}
}
