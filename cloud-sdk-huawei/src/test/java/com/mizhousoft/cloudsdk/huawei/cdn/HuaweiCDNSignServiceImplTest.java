package com.mizhousoft.cloudsdk.huawei.cdn;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mizhousoft.cloudsdk.cdn.CDNProfile;

/**
 * HuaweiCDNSignServiceImpl Test
 *
 * @version
 */
public class HuaweiCDNSignServiceImplTest
{
	private static final String ENDPOINT = "https://cdn.example.com/";

	private static final String SECRET_KEY = "secret-key";

	private static final String PATH = "/test/test.txt";

	@Test
	public void testTypeA()
	{
		HuaweiCDNSignServiceImpl service = createService("TypeA", true);
		String url = service.signUrl("test/test.txt", 123, 60_000);

		URI uri = URI.create(url);
		Assertions.assertEquals("/test/test.txt", uri.getPath());

		String authKey = parseQuery(uri.getRawQuery()).get("auth_key");
		String[] parts = authKey.split("-", 4);
		Assertions.assertEquals(4, parts.length);
		Assertions.assertEquals("123", parts[2]);

		String expected = DigestUtils.md5Hex(PATH + "-" + parts[0] + "-" + parts[1] + "-" + parts[2] + "-" + SECRET_KEY);
		Assertions.assertEquals(expected, parts[3]);
	}

	@Test
	public void testTypeB()
	{
		HuaweiCDNSignServiceImpl service = createService("TypeB", true);
		String url = service.signUrl("test/test.txt", 123, 60_000);

		String[] parts = URI.create(url).getPath().substring(1).split("/");
		String timestamp = parts[0];
		String sign = parts[1];
		String signedPath = "/" + String.join("/", Arrays.copyOfRange(parts, 2, parts.length));

		Assertions.assertEquals(PATH, signedPath);
		Assertions.assertEquals(DigestUtils.md5Hex(SECRET_KEY + timestamp + signedPath), sign);
	}

	@Test
	public void testTypeC()
	{
		HuaweiCDNSignServiceImpl service = createService("TypeC", true);
		String url = service.signUrl("test/test.txt", 123, 60_000);

		String[] parts = URI.create(url).getPath().substring(1).split("/");
		String sign = parts[0];
		String timestamp = parts[1];
		String signedPath = "/" + String.join("/", Arrays.copyOfRange(parts, 2, parts.length));

		Assertions.assertEquals(PATH, signedPath);
		Assertions.assertEquals(DigestUtils.md5Hex(SECRET_KEY + signedPath + timestamp), sign);
	}

	@Test
	public void testTypeD()
	{
		HuaweiCDNSignServiceImpl service = createService("TypeD", true);
		String url = service.signUrl("test/test.txt", 123, 60_000);

		URI uri = URI.create(url);
		Map<String, String> query = parseQuery(uri.getRawQuery());
		String timestamp = query.get("t");
		String sign = query.get("sign");

		Assertions.assertEquals(PATH, uri.getPath());
		Assertions.assertEquals(DigestUtils.md5Hex(SECRET_KEY + PATH + timestamp), sign);
	}

	@Test
	public void testDisabled()
	{
		HuaweiCDNSignServiceImpl service = createService("TypeD", false);
		String url = service.signUrl("test/test.txt", 123, 60_000);

		Assertions.assertEquals("https://cdn.example.com/test/test.txt", url);
	}

	private HuaweiCDNSignServiceImpl createService(String authzMode, boolean authzEnable)
	{
		CDNProfile profile = new CDNProfile();
		profile.setEndpoint(ENDPOINT);
		profile.setAuthzEnable(authzEnable);
		profile.setAuthzMode(authzMode);
		profile.setSecretKey(SECRET_KEY);

		return new HuaweiCDNSignServiceImpl(profile);
	}

	private Map<String, String> parseQuery(String rawQuery)
	{
		Map<String, String> query = new LinkedHashMap<>();
		for (String pair : rawQuery.split("&"))
		{
			String[] parts = pair.split("=", 2);
			query.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
			        parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
		}

		return query;
	}
}
