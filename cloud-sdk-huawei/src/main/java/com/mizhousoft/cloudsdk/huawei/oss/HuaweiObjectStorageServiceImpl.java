package com.mizhousoft.cloudsdk.huawei.oss;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import com.mizhousoft.cloudsdk.CloudSDKException;
import com.mizhousoft.cloudsdk.oss.OSSTempCredential;
import com.mizhousoft.cloudsdk.oss.ObjectMetadata;
import com.mizhousoft.cloudsdk.oss.ObjectStorageService;

/**
 * 华为OBS对象存储服务
 *
 * 实现ObjectStorageService，将对象操作委托给HuaweiOBSClient执行。
 *
 * @version
 */
public class HuaweiObjectStorageServiceImpl implements ObjectStorageService
{
	/**
	 * 华为OBS协议客户端
	 */
	private final HuaweiOBSClient obsClient;

	/**
	 * 当前桶的华为OBS配置
	 */
	private final HuaweiOSSProfile profile;

	/**
	 * 使用OBS配置创建对象存储服务
	 *
	 * @param profile 华为OBS配置
	 * @throws CloudSDKException 创建OBS客户端失败
	 */
	public HuaweiObjectStorageServiceImpl(HuaweiOSSProfile profile) throws CloudSDKException
	{
		this(HuaweiOBSClientBuilder.build(profile), profile);
	}

	/**
	 * 使用OBS客户端和配置创建对象存储服务
	 *
	 * @param obsClient 华为OBS协议客户端
	 * @param profile 华为OBS配置
	 */
	public HuaweiObjectStorageServiceImpl(HuaweiOBSClient obsClient, HuaweiOSSProfile profile)
	{
		this.obsClient = obsClient;
		this.profile = profile;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void putObject(String bucketName, String objectName, File localFile) throws CloudSDKException
	{
		obsClient.putObject(bucketName, objectName, localFile);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void putObject(String bucketName, String objectName, InputStream input, long contentLength, String contentType)
	        throws CloudSDKException
	{
		obsClient.putObject(bucketName, objectName, input, contentLength, contentType);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void copyObject(String sourceBucketName, String sourceKey, String destinationBucketName, String destinationKey)
	        throws CloudSDKException
	{
		obsClient.copyObject(sourceBucketName, sourceKey, destinationBucketName, destinationKey);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void deleteObject(String bucketName, String objectName) throws CloudSDKException
	{
		obsClient.deleteObject(bucketName, objectName);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void deleteObjects(String bucketName, Collection<String> objectNames) throws CloudSDKException
	{
		obsClient.deleteObjects(bucketName, objectNames);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void getObject(String bucketName, String objectName, File file) throws CloudSDKException
	{
		obsClient.getObject(bucketName, objectName, file);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ObjectMetadata getObjectMetadata(String bucketName, String objectName) throws CloudSDKException
	{
		return obsClient.getObjectMetadata(bucketName, objectName);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public OSSTempCredential getUploadTempCredential(String bucketName, Set<String> objectNames, int oneDurationSeconds)
	        throws CloudSDKException
	{
		return obsClient.getUploadTempCredential(bucketName, objectNames, oneDurationSeconds);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public OSSTempCredential getUploadTempCredential(String bucketName, String[] allowPrefixes, int oneDurationSeconds)
	        throws CloudSDKException
	{
		return obsClient.getUploadTempCredential(bucketName, allowPrefixes, oneDurationSeconds);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public URL genPresignedDownloadUrl(String bucketName, String objectName, long signExpired) throws CloudSDKException
	{
		return obsClient.genPresignedDownloadUrl(bucketName, objectName, signExpired);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public URL genPresignedUploadUrl(String bucketName, String objectName, long signExpired, String contentMd5) throws CloudSDKException
	{
		return obsClient.genPresignedUploadUrl(bucketName, objectName, signExpired, contentMd5);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public URL genPresignedUploadUrl(String bucketName, String objectName, long signExpired, String contentMd5,
	        Map<String, String> headerMap) throws CloudSDKException
	{
		return obsClient.genPresignedUploadUrl(bucketName, objectName, signExpired, contentMd5, headerMap);
	}

	/**
	 * 获取当前桶的华为OBS配置
	 *
	 * @return 华为OBS配置
	 */
	public HuaweiOSSProfile getProfile()
	{
		return profile;
	}
}
