package com.mizhousoft.cloudsdk.huawei.auth;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * OBSV4Signer Test
 *
 * @version
 */
public class OBSV4SignerTest
{
	@Test
	public void testSignHeaders()
	{
		ICredential credential = new ICredential();
		credential.setAccessKey("AK");
		credential.setSecretKey("secret");

		URI uri = URI.create("https://bucket.obs.cn-north-4.myhuaweicloud.com/test/a.txt?delete");
		Map<String, String> headers = Map.of("host", "bucket.obs.cn-north-4.myhuaweicloud.com", "content-type", "text/plain");

		Map<String, String> signedHeaders = OBSV4Signer.getInstance()
		        .signHeaders("GET", uri, headers, credential, Instant.parse("2026-01-02T03:04:05Z"));

		Assertions.assertEquals(OBSV4Signer.EMPTY_PAYLOAD_SHA256, signedHeaders.get("x-amz-content-sha256"));
		Assertions.assertEquals("20260102T030405Z", signedHeaders.get("x-amz-date"));
		Assertions.assertEquals("AWS4-HMAC-SHA256 Credential=AK/20260102/region/s3/aws4_request,"
		        + "SignedHeaders=content-type;host;x-amz-content-sha256;x-amz-date,"
		        + "Signature=08fd53e30ace889c232367f3737664371c0e3d6ac624ff4a3d490b39736b40e3", signedHeaders.get("Authorization"));
	}

	@Test
	public void testPresignMovesSecurityTokenToQuery()
	{
		ICredential credential = new ICredential();
		credential.setAccessKey("AK");
		credential.setSecretKey("secret");

		URI uri = URI.create("https://bucket.obs.cn-north-4.myhuaweicloud.com/dir/test.txt");
		Map<String, String> headers = Map.of("Content-MD5", "md5", "x-amz-security-token", "token");

		URI signedUri = OBSV4Signer.getInstance().presign("PUT", uri, headers, credential, 60, Instant.parse("2026-01-02T03:04:05Z"));

		String query = signedUri.getRawQuery();
		Assertions.assertTrue(query.contains("X-Amz-Algorithm=AWS4-HMAC-SHA256"));
		Assertions.assertTrue(query.contains("X-Amz-Credential=AK%2F20260102%2Fregion%2Fs3%2Faws4_request"));
		Assertions.assertTrue(query.contains("X-Amz-Date=20260102T030405Z"));
		Assertions.assertTrue(query.contains("X-Amz-Expires=60"));
		Assertions.assertTrue(query.contains("X-Amz-SignedHeaders=content-md5%3Bhost"));
		Assertions.assertTrue(query.contains("X-Amz-Security-Token=token"));
		Assertions.assertTrue(query.contains("X-Amz-Signature="));
	}
}
