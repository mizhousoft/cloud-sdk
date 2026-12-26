package com.mizhousoft.cloudsdk.huawei.oss;

import java.io.File;
import java.net.URL;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mizhousoft.cloudsdk.CloudSDKException;
import com.mizhousoft.cloudsdk.oss.OSSTempCredential;
import com.mizhousoft.cloudsdk.oss.ObjectMetadata;
import com.mizhousoft.cloudsdk.oss.ObjectStorageService;
import com.mizhousoft.cloudsdk.util.FileDigestUtils;

/**
 * HuaweiOBSClient Test
 *
 * @version
 */
public class HuaweiOBSClientTest
{
	private static final String ACCESSKEY = "";

	private static final String SECRETKEY = "";

	private static final String ENDPOINT = "https://obs.cn-north-4.myhuaweicloud.com";

	private static final String REGION = "cn-south-1";

	private static final String STS_ENDPOINT = "https://iam.cn-north-4.myhuaweicloud.com";

	private static final String AGENCY_NAME = "";

	private static final String DOMAIN_NAME = "";

	private static final String BUCKETNAME = "";

	private static final String OBJECTNAME = "test/test.txt";

	private ObjectStorageService objectStorageService;

	private HuaweiOBSClient obsClient;

	@BeforeEach
	public void before() throws CloudSDKException
	{
		HuaweiOSSProfile profile = new HuaweiOSSProfile();
		profile.setAccessKey(ACCESSKEY);
		profile.setSecretKey(SECRETKEY);
		profile.setEndpoint(ENDPOINT);
		profile.setRegion(REGION);
		profile.setStsEndpoint(STS_ENDPOINT);
		profile.setAgencyName(AGENCY_NAME);
		profile.setDomainName(DOMAIN_NAME);

		this.obsClient = HuaweiOBSClientBuilder.build(profile);
		this.objectStorageService = new HuaweiObjectStorageServiceImpl(obsClient, profile);
	}

	@AfterEach
	public void after()
	{
		if (null != obsClient)
		{
			obsClient.close();
		}
	}

	@Test
	public void testBucketExists()
	{
		try
		{
			boolean exists = obsClient.doesBucketExist(BUCKETNAME);

			Assertions.assertTrue(exists);
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	@Test
	public void testPutObject()
	{
		File localFile = getTestFile();

		try
		{
			objectStorageService.putObject(BUCKETNAME, OBJECTNAME, localFile);
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	@Test
	public void testDeleteObject()
	{
		try
		{
			objectStorageService.deleteObject(BUCKETNAME, OBJECTNAME);
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	@Test
	public void testGetObjectMetadata()
	{
		try
		{
			ObjectMetadata objectMetadata = objectStorageService.getObjectMetadata(BUCKETNAME, OBJECTNAME);
			Assertions.assertNotNull(objectMetadata);
			Assertions.assertEquals(OBJECTNAME, objectMetadata.getObjectName());
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	@Test
	public void testGetUploadTempCredential()
	{
		try
		{
			Set<String> objectNames = Set.of(OBJECTNAME);
			OSSTempCredential credential = objectStorageService.getUploadTempCredential(BUCKETNAME, objectNames, 900);
			Assertions.assertNotNull(credential);
			Assertions.assertNotNull(credential.getSecretId());
			Assertions.assertNotNull(credential.getSecretKey());
			Assertions.assertNotNull(credential.getToken());
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	@Test
	public void testGenPresignedDownloadUrl()
	{
		try
		{
			long signExpired = 60 * 1000;
			URL url = objectStorageService.genPresignedDownloadUrl(BUCKETNAME, OBJECTNAME, signExpired);

			Assertions.assertNotNull(url);
			Assertions.assertTrue(url.toString().contains("X-Amz-Signature="));
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	@Test
	public void testGenPresignedUploadUrl()
	{
		try
		{
			File localFile = getTestFile();
			String contentMd5 = FileDigestUtils.md5AsBase64(localFile);
			long signExpired = 60 * 1000;
			URL url = objectStorageService.genPresignedUploadUrl(BUCKETNAME, OBJECTNAME, signExpired, contentMd5);

			Assertions.assertNotNull(url);
			Assertions.assertTrue(url.toString().contains("X-Amz-Signature="));
		}
		catch (CloudSDKException e)
		{
			Assertions.fail(e.getMessage(), e);
		}
	}

	private File getTestFile()
	{
		URL resource = HuaweiOBSClientTest.class.getClassLoader().getResource("test.txt");
		if (null == resource)
		{
			throw new IllegalStateException("Test resource test.txt not found.");
		}

		return new File(resource.getPath());
	}
}
