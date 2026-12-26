package com.mizhousoft.huawei.boot.oss;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.mizhousoft.cloudsdk.oss.OSSClient;
import com.mizhousoft.huawei.boot.oss.properties.OSSProfileListProperties;
import com.mizhousoft.huawei.boot.oss.properties.OSSProfileProperties;

/**
 * OSSProfileProperties Test
 *
 * @version
 */
@SpringBootTest(classes = DemoApplication.class)
public class OSSProfilePropertiesTest
{
	@Autowired
	private OSSProfileListProperties listProperties;

	@Autowired
	private OSSClient ossClient;

	@Test
	public void test()
	{
		Assertions.assertEquals(1, listProperties.getList().size());
		OSSProfileProperties properties = listProperties.getList().get(0);
		Assertions.assertEquals("default", properties.getIdentifier());
		Assertions.assertEquals("unit-bucket", properties.getBucketName());
		Assertions.assertEquals("https://obs.cn-north-4.myhuaweicloud.com", properties.getOssEndpoint());
		Assertions.assertEquals("obs-agency", properties.getAgencyName());
		Assertions.assertEquals("example-domain", properties.getDomainName());
		Assertions.assertTrue(properties.isPathStyle());

		Assertions.assertEquals("unit-bucket", ossClient.getBucketName("default"));
		Assertions.assertNotNull(ossClient.getObjectServiceByIdentifier("default"));
		Assertions.assertNotNull(ossClient.getCDNServiceByIdentifier("default"));
	}
}
