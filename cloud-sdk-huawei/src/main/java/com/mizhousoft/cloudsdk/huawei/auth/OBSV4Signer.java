package com.mizhousoft.cloudsdk.huawei.auth;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.mizhousoft.commons.lang.HexUtils;

/**
 * OBS V4签名
 *
 * 参考com.huaweicloud:esdk-obs-java:3.26.9中的V4Authentication。
 *
 * @version
 */
public class OBSV4Signer
{
	public static final String ALGORITHM = "AWS4-HMAC-SHA256";

	public static final String SERVICE = "s3";

	public static final String REQUEST_TAG = "aws4_request";

	/**
	 * OBS SDK 3.26.9 V4签名使用的固定区域值。
	 */
	public static final String DEFAULT_SIGNING_REGION = "region";

	public static final String EMPTY_PAYLOAD_SHA256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

	public static final String UNSIGNED_PAYLOAD = "UNSIGNED-PAYLOAD";

	private static final DateTimeFormatter SHORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

	private static final DateTimeFormatter LONG_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
	        .withZone(ZoneOffset.UTC);

	private static final OBSV4Signer INSTANCE = new OBSV4Signer();

	private final Hasher hasher = new SHA256Hasher();

	protected OBSV4Signer()
	{
	}

	public static OBSV4Signer getInstance()
	{
		return INSTANCE;
	}

	/**
	 * 签名请求
	 *
	 * @param method HTTP方法
	 * @param uri 请求地址
	 * @param headers 需要参与签名的请求头
	 * @param credential 凭证
	 * @return 包含签名及时间信息的请求头
	 */
	public Map<String, String> signHeaders(String method, URI uri, Map<String, String> headers, ICredential credential)
	{
		return signHeaders(method, uri, headers, credential, Instant.now());
	}

	/**
	 * 签名请求
	 *
	 * @param method HTTP方法
	 * @param uri 请求地址
	 * @param headers 需要参与签名的请求头
	 * @param credential 凭证
	 * @param requestTime 请求时间
	 * @return 包含签名及时间信息的请求头
	 */
	public Map<String, String> signHeaders(String method, URI uri, Map<String, String> headers, ICredential credential, Instant requestTime)
	{
		String longDate = LONG_DATE_FORMATTER.format(requestTime);
		String shortDate = SHORT_DATE_FORMATTER.format(requestTime);

		Map<String, String> signedHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		if (headers != null)
		{
			headers.forEach((key, value) -> {
				if (null != key && !key.isBlank())
				{
					signedHeaders.put(key.trim(), null == value ? "" : value.trim());
				}
			});
		}

		signedHeaders.put("x-amz-content-sha256", EMPTY_PAYLOAD_SHA256);
		signedHeaders.put("x-amz-date", longDate);

		String canonicalRequest = buildCanonicalRequest(method, uri, signedHeaders, EMPTY_PAYLOAD_SHA256);
		String authorization = buildAuthorization(method,
		        canonicalRequest,
		        signedHeaders,
		        shortDate,
		        longDate,
		        credential.getAccessKey(),
		        credential.getSecretKey(),
		        DEFAULT_SIGNING_REGION);

		Map<String, String> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		result.putAll(signedHeaders);
		result.put("Authorization", authorization);

		return result;
	}

	/**
	 * 生成预签名地址
	 *
	 * @param method HTTP方法
	 * @param uri 基础请求地址
	 * @param headers 需要签名的请求头
	 * @param credential 凭证
	 * @param expiresSeconds 过期时间，单位秒
	 * @return 预签名地址
	 */
	public URI presign(String method, URI uri, Map<String, String> headers, ICredential credential, long expiresSeconds)
	{
		return presign(method, uri, headers, credential, expiresSeconds, Instant.now());
	}

	/**
	 * 生成预签名地址
	 *
	 * @param method HTTP方法
	 * @param uri 基础请求地址
	 * @param headers 需要签名的请求头
	 * @param credential 凭证
	 * @param expiresSeconds 过期时间，单位秒
	 * @param requestTime 请求时间
	 * @return 预签名地址
	 */
	public URI presign(String method, URI uri, Map<String, String> headers, ICredential credential, long expiresSeconds,
	        Instant requestTime)
	{
		String longDate = LONG_DATE_FORMATTER.format(requestTime);
		String shortDate = SHORT_DATE_FORMATTER.format(requestTime);
		long expires = Math.max(1L, expiresSeconds);

		Map<String, String> signedHeaders = normalizeHeaders(headers);
		if (!containsHeader(signedHeaders, "host"))
		{
			signedHeaders.put("host", getHost(uri));
		}

		String securityToken = removeHeader(signedHeaders, "x-amz-security-token");
		String signedHeaderNames = String.join(";", sortedLowerCaseKeys(signedHeaders));
		String canonicalHeaders = buildCanonicalHeaders(signedHeaders);

		Map<String, String> queryParams = new TreeMap<>();
		queryParams.put("X-Amz-Algorithm", ALGORITHM);
		queryParams.put("X-Amz-Credential",
		        credential.getAccessKey() + "/" + shortDate + "/" + DEFAULT_SIGNING_REGION + "/" + SERVICE + "/" + REQUEST_TAG);
		queryParams.put("X-Amz-Date", longDate);
		queryParams.put("X-Amz-Expires", String.valueOf(expires));
		queryParams.put("X-Amz-SignedHeaders", signedHeaderNames);

		if (null != securityToken && !securityToken.isBlank())
		{
			queryParams.put("X-Amz-Security-Token", securityToken);
		}

		String canonicalQueryString = buildCanonicalQueryString(queryParams);
		String canonicalRequest = buildCanonicalRequest(method,
		        uri,
		        signedHeaderNames,
		        canonicalHeaders,
		        canonicalQueryString,
		        UNSIGNED_PAYLOAD);
		String signature = calculateSignature(method,
		        canonicalRequest,
		        shortDate,
		        longDate,
		        credential.getSecretKey(),
		        DEFAULT_SIGNING_REGION);

		String queryString = canonicalQueryString + "&X-Amz-Signature=" + signature;
		String base = uri.getScheme() + "://" + uri.getRawAuthority() + uri.getRawPath();

		return URI.create(base + "?" + queryString);
	}

	private String buildCanonicalRequest(String method, URI uri, Map<String, String> headers, String payloadHash)
	{
		List<String> sortedHeaderNames = sortedLowerCaseKeys(headers);
		String signedHeaderNames = String.join(";", sortedHeaderNames);
		String canonicalHeaders = buildCanonicalHeaders(headers);
		String canonicalQueryString = buildCanonicalQueryString(parseQuery(uri.getRawQuery()));

		return buildCanonicalRequest(method, uri, signedHeaderNames, canonicalHeaders, canonicalQueryString, payloadHash);
	}

	private String buildCanonicalRequest(String method, URI uri, String signedHeaderNames, String canonicalHeaders,
	        String canonicalQueryString, String payloadHash)
	{
		String canonicalUri = uri.getRawPath();
		if (null == canonicalUri || canonicalUri.isEmpty())
		{
			canonicalUri = "/";
		}

		return new StringBuilder(256).append(method.toUpperCase(Locale.ROOT))
		        .append('\n')
		        .append(canonicalUri)
		        .append('\n')
		        .append(canonicalQueryString)
		        .append('\n')
		        .append(canonicalHeaders)
		        .append('\n')
		        .append(signedHeaderNames)
		        .append('\n')
		        .append(payloadHash)
		        .toString();
	}

	private String buildAuthorization(String method, String canonicalRequest, Map<String, String> headers, String shortDate,
	        String longDate, String accessKey, String secretKey, String region)
	{
		String signature = calculateSignature(method, canonicalRequest, shortDate, longDate, secretKey, region);
		String signedHeaderNames = String.join(";", sortedLowerCaseKeys(headers));
		String credentialScope = shortDate + "/" + region + "/" + SERVICE + "/" + REQUEST_TAG;

		return ALGORITHM + " Credential=" + accessKey + "/" + credentialScope + ",SignedHeaders=" + signedHeaderNames + ",Signature="
		        + signature;
	}

	private String calculateSignature(String method, String canonicalRequest, String shortDate, String longDate, String secretKey,
	        String region)
	{
		String canonicalRequestHash = hashHex(canonicalRequest.getBytes(StandardCharsets.UTF_8));
		String credentialScope = shortDate + "/" + region + "/" + SERVICE + "/" + REQUEST_TAG;
		String stringToSign = ALGORITHM + "\n" + longDate + "\n" + credentialScope + "\n" + canonicalRequestHash;

		byte[] dateKey = hmac(("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8), shortDate);
		byte[] regionKey = hmac(dateKey, region);
		byte[] serviceKey = hmac(regionKey, SERVICE);
		byte[] signingKey = hmac(serviceKey, REQUEST_TAG);
		byte[] signature = hasher.hmac(stringToSign.getBytes(StandardCharsets.UTF_8), signingKey);

		return HexUtils.encodeHexString(signature, true);
	}

	private byte[] hmac(byte[] key, String data)
	{
		return hasher.hmac(data.getBytes(StandardCharsets.UTF_8), key);
	}

	private String hashHex(byte[] data)
	{
		return HexUtils.encodeHexString(hasher.hash(data), true);
	}

	private Map<String, String> normalizeHeaders(Map<String, String> headers)
	{
		Map<String, String> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		if (null != headers)
		{
			headers.forEach((key, value) -> {
				if (null != key && !key.isBlank())
				{
					result.put(key.trim(), null == value ? "" : value.trim());
				}
			});
		}

		return result;
	}

	private List<String> sortedLowerCaseKeys(Map<String, String> headers)
	{
		if (null == headers || headers.isEmpty())
		{
			return Collections.emptyList();
		}

		List<String> sorted = new ArrayList<>(headers.size());
		headers.keySet().forEach(key -> sorted.add(key.toLowerCase(Locale.ROOT)));
		Collections.sort(sorted);

		return sorted;
	}

	private String buildCanonicalHeaders(Map<String, String> headers)
	{
		if (null == headers || headers.isEmpty())
		{
			return "";
		}

		Map<String, String> lowerCaseHeaders = new TreeMap<>();
		headers.forEach((key, value) -> lowerCaseHeaders.put(key.toLowerCase(Locale.ROOT), value));

		StringBuilder builder = new StringBuilder();
		lowerCaseHeaders.forEach((key, value) -> {
			builder.append(key).append(':').append(normalizeHeaderValue(value)).append('\n');
		});

		return builder.toString();
	}

	private String normalizeHeaderValue(String value)
	{
		if (null == value)
		{
			return "";
		}

		return value.trim().replaceAll("\\s+", " ");
	}

	private String buildCanonicalQueryString(Map<String, String> queryParams)
	{
		if (null == queryParams || queryParams.isEmpty())
		{
			return "";
		}

		Map<String, String> encoded = new TreeMap<>();
		queryParams.forEach((key, value) -> {
			if (null != key)
			{
				encoded.put(SignUtils.urlEncode(key, false), SignUtils.urlEncode(value, false));
			}
		});

		StringBuilder builder = new StringBuilder();
		encoded.forEach((key, value) -> {
			if (builder.length() > 0)
			{
				builder.append('&');
			}

			builder.append(key).append('=').append(value);
		});

		return builder.toString();
	}

	private Map<String, String> parseQuery(String query)
	{
		Map<String, String> params = new TreeMap<>();
		if (null == query || query.isBlank())
		{
			return params;
		}

		for (String pair : query.split("&"))
		{
			String[] keyValue = pair.split("=", 2);
			String key = decodeQueryValue(keyValue[0]);
			String value = keyValue.length > 1 ? decodeQueryValue(keyValue[1]) : "";
			params.put(key, value);
		}

		return params;
	}

	private String decodeQueryValue(String value)
	{
		try
		{
			return java.net.URLDecoder.decode(value, StandardCharsets.UTF_8);
		}
		catch (IllegalArgumentException e)
		{
			return value;
		}
	}

	private boolean containsHeader(Map<String, String> headers, String name)
	{
		return headers.keySet().stream().anyMatch(key -> key.equalsIgnoreCase(name));
	}

	private String removeHeader(Map<String, String> headers, String name)
	{
		Iterator<Map.Entry<String, String>> iterator = headers.entrySet().iterator();
		while (iterator.hasNext())
		{
			Map.Entry<String, String> entry = iterator.next();
			if (entry.getKey().equalsIgnoreCase(name))
			{
				String value = entry.getValue();
				iterator.remove();
				return value;
			}
		}

		return null;
	}

	private String getHost(URI uri)
	{
		if (-1 == uri.getPort())
		{
			return uri.getHost();
		}

		return uri.getHost() + ":" + uri.getPort();
	}
}
