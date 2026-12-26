package com.mizhousoft.cloudsdk.huawei.oss;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mizhousoft.cloudsdk.CloudSDKException;
import com.mizhousoft.cloudsdk.huawei.auth.AKSKSigner;
import com.mizhousoft.cloudsdk.huawei.auth.ICredential;
import com.mizhousoft.cloudsdk.huawei.auth.OBSV4Signer;
import com.mizhousoft.cloudsdk.huawei.auth.SignUtils;
import com.mizhousoft.cloudsdk.huawei.core.impl.DefaultHttpRequest;
import com.mizhousoft.cloudsdk.huawei.core.http.MediaType;
import com.mizhousoft.cloudsdk.huawei.oss.response.StsCredential;
import com.mizhousoft.cloudsdk.huawei.oss.response.StsResponse;
import com.mizhousoft.cloudsdk.huawei.oss.request.OBSRequestTarget;
import com.mizhousoft.cloudsdk.oss.OSSTempCredential;
import com.mizhousoft.cloudsdk.oss.ObjectMetadata;
import com.mizhousoft.commons.json.JSONException;
import com.mizhousoft.commons.json.JSONUtils;
import com.mizhousoft.commons.lang.LocalDateTimeUtils;

/**
 * 华为OBS协议客户端
 *
 * 参考com.huaweicloud:esdk-obs-java:3.26.9实现，不依赖华为OBS SDK。
 *
 * @version
 */
public class HuaweiOBSClient
{
	private static final Logger LOG = LoggerFactory.getLogger(HuaweiOBSClient.class);

	/**
	 * 华为OBS配置
	 */
	private final HuaweiOSSProfile profile;

	/**
	 * 解析后的OBS Endpoint
	 */
	private final URI endpointUri;

	/**
	 * HTTP请求客户端
	 */
	private final HttpClient httpClient;

	/**
	 * AK/SK访问凭证
	 */
	private final ICredential credential;

	/**
	 * 客户端是否已关闭
	 */
	private volatile boolean closed;

	/**
	 * 构造函数
	 *
	 * @param profile
	 * @throws CloudSDKException
	 */
	public HuaweiOBSClient(HuaweiOSSProfile profile) throws CloudSDKException
	{
		HuaweiOBSClientBuilder.validate(profile);

		this.profile = profile;
		this.endpointUri = parseEndpoint(profile.getEndpoint());
		this.credential = toCredential(profile);
		this.httpClient = HttpClient.newBuilder()
		        .connectTimeout(Duration.ofMillis(Math.max(1L, profile.getConnectTimeout())))
		        .followRedirects(HttpClient.Redirect.NEVER)
		        .build();
	}

	/**
	 * 检索存储桶是否存在且是否有权限访问
	 *
	 * @param bucketName
	 * @return
	 * @throws CloudSDKException
	 */
	public boolean doesBucketExist(String bucketName) throws CloudSDKException
	{
		requireBucketName(bucketName);
		HttpResponse<byte[]> response = sendBytes("HEAD",
		        bucketName,
		        null,
		        null,
		        Collections.emptyMap(),
		        HttpRequest.BodyPublishers.noBody(),
		        profile.getRequestTimeout());

		if (200 == response.statusCode())
		{
			return true;
		}
		if (404 == response.statusCode())
		{
			return false;
		}

		throw createException("HEAD", response);
	}

	/**
	 * 上传文件
	 *
	 * @param bucketName
	 * @param objectName
	 * @param localFile
	 * @throws CloudSDKException
	 */
	public void putObject(String bucketName, String objectName, File localFile) throws CloudSDKException
	{
		requireBucketName(bucketName);
		String key = normalizeObjectName(objectName);
		if (null == localFile || !localFile.isFile())
		{
			throw new CloudSDKException("Local file does not exist.");
		}

		Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		headers.put(HuaweiOBSConstants.CONTENT_TYPE, getContentType(key, localFile));

		try
		{
			HttpResponse<byte[]> response = sendBytes("PUT",
			        bucketName,
			        key,
			        null,
			        headers,
			        HttpRequest.BodyPublishers.ofFile(localFile.toPath()),
			        profile.getRequestTimeout());
			ensureSuccess("PUT", response);
		}
		catch (IOException e)
		{
			throw new CloudSDKException("Read local file failed.", e);
		}
	}

	/**
	 * 上传对象
	 *
	 * @param bucketName
	 * @param objectName
	 * @param input
	 * @param contentLength
	 * @param contentType
	 * @throws CloudSDKException
	 */
	public void putObject(String bucketName, String objectName, InputStream input, long contentLength, String contentType)
	        throws CloudSDKException
	{
		if (null == input)
		{
			throw new CloudSDKException("Input stream is null.");
		}

		try
		{
			requireBucketName(bucketName);
			String key = normalizeObjectName(objectName);

			Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
			String actualContentType = StringUtils.isBlank(contentType) ? getContentType(key, null) : contentType;
			headers.put(HuaweiOBSConstants.CONTENT_TYPE, actualContentType);

			HttpRequest.BodyPublisher bodyPublisher;
			if (contentLength >= 0)
			{
				bodyPublisher = HttpRequest.BodyPublishers.fromPublisher(HttpRequest.BodyPublishers.ofInputStream(() -> input),
				        contentLength);
			}
			else
			{
				bodyPublisher = HttpRequest.BodyPublishers.ofInputStream(() -> input);
			}

			HttpResponse<byte[]> response = sendBytes("PUT", bucketName, key, null, headers, bodyPublisher, profile.getRequestTimeout());
			ensureSuccess("PUT", response);
		}
		finally
		{
			try
			{
				input.close();
			}
			catch (IOException e)
			{
				LOG.error("Close file input stream failed.", e);
			}
		}
	}

	/**
	 * 拷贝对象
	 *
	 * @param sourceBucketName
	 * @param sourceKey
	 * @param destinationBucketName
	 * @param destinationKey
	 * @throws CloudSDKException
	 */
	public void copyObject(String sourceBucketName, String sourceKey, String destinationBucketName, String destinationKey)
	        throws CloudSDKException
	{
		requireBucketName(sourceBucketName);
		requireBucketName(destinationBucketName);
		String sourceObjectName = normalizeObjectName(sourceKey);
		String destinationObjectName = normalizeObjectName(destinationKey);

		Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		String copySource = SignUtils.urlEncode(sourceBucketName, false) + "/" + SignUtils.urlEncode(sourceObjectName, false);
		headers.put(HuaweiOBSConstants.X_AMZ_COPY_SOURCE, copySource);
		headers.put(HuaweiOBSConstants.X_AMZ_METADATA_DIRECTIVE, "COPY");

		HttpResponse<byte[]> response = sendBytes("PUT",
		        destinationBucketName,
		        destinationObjectName,
		        null,
		        headers,
		        HttpRequest.BodyPublishers.noBody(),
		        profile.getRequestTimeout());
		ensureSuccess("PUT", response);

		String body = bodyAsString(response.body());
		if (body.contains("<Error>"))
		{
			throw createExceptionFromXml(response.statusCode(), body, response);
		}
	}

	/**
	 * 删除对象
	 *
	 * @param bucketName
	 * @param objectName
	 * @throws CloudSDKException
	 */
	public void deleteObject(String bucketName, String objectName) throws CloudSDKException
	{
		if (StringUtils.isBlank(bucketName) || StringUtils.isBlank(objectName))
		{
			LOG.warn("Object can not delete, bucket name is {}, object name is {}.", bucketName, objectName);
			return;
		}

		String key = normalizeObjectName(objectName);
		HttpResponse<byte[]> response = sendBytes("DELETE",
		        bucketName,
		        key,
		        null,
		        Collections.emptyMap(),
		        HttpRequest.BodyPublishers.noBody(),
		        profile.getRequestTimeout());
		ensureSuccess("DELETE", response);
	}

	/**
	 * 批量删除对象
	 *
	 * @param bucketName
	 * @param objectNames
	 * @throws CloudSDKException
	 */
	public void deleteObjects(String bucketName, Collection<String> objectNames) throws CloudSDKException
	{
		if (StringUtils.isBlank(bucketName) || null == objectNames || objectNames.isEmpty())
		{
			LOG.warn("Object can not delete, bucket name is {}, object names is {}.", bucketName, objectNames);
			return;
		}

		List<String> names = new ArrayList<>(objectNames);
		for (int fromIndex = 0; fromIndex < names.size(); fromIndex += HuaweiOBSConstants.DELETE_BATCH_SIZE)
		{
			int toIndex = Math.min(fromIndex + HuaweiOBSConstants.DELETE_BATCH_SIZE, names.size());
			doDeleteObjects(bucketName, names.subList(fromIndex, toIndex));
		}
	}

	private void doDeleteObjects(String bucketName, List<String> objectNames) throws CloudSDKException
	{
		String xml = HuaweiOBSXmlUtils.buildDeleteObjectsXml(objectNames);
		byte[] body = xml.getBytes(StandardCharsets.UTF_8);

		Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		headers.put(HuaweiOBSConstants.CONTENT_TYPE, HuaweiOBSConstants.XML_CONTENT_TYPE);
		headers.put(HuaweiOBSConstants.CONTENT_MD5, md5AsBase64(body));

		Map<String, String> query = new LinkedHashMap<>();
		query.put("delete", null);

		HttpResponse<byte[]> response = sendBytes("POST",
		        bucketName,
		        null,
		        query,
		        headers,
		        HttpRequest.BodyPublishers.ofByteArray(body),
		        profile.getRequestTimeout());
		ensureSuccess("POST", response);

		String responseBody = bodyAsString(response.body());
		if (responseBody.contains("<Error>"))
		{
			throw createExceptionFromXml(response.statusCode(), responseBody, response);
		}

		LOG.info("Delete objects successfully. bucketName is {}, objectNames are {}.", bucketName, StringUtils.join(objectNames, ","));
	}

	/**
	 * 获取对象
	 *
	 * @param bucketName
	 * @param objectName
	 * @param file
	 * @throws CloudSDKException
	 */
	public void getObject(String bucketName, String objectName, File file) throws CloudSDKException
	{
		requireBucketName(bucketName);
		String key = normalizeObjectName(objectName);
		if (null == file)
		{
			throw new CloudSDKException("Destination file is null.");
		}

		OBSRequestTarget target = buildTarget(bucketName, key, null);
		HttpRequest request = buildSignedHttpRequest("GET",
		        target,
		        Collections.emptyMap(),
		        HttpRequest.BodyPublishers.noBody(),
		        profile.getRequestTimeout());

		try
		{
			HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
			try (InputStream responseBody = response.body())
			{
				if (response.statusCode() < 200 || response.statusCode() >= 300)
				{
					byte[] errorBody = responseBody.readNBytes(1024 * 1024);
					throw createExceptionFromXml(response.statusCode(), bodyAsString(errorBody), response);
				}

				Files.copy(responseBody, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
			}
		}
		catch (IOException e)
		{
			throw new CloudSDKException("Get object failed.", e);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new CloudSDKException("Get object interrupted.", e);
		}
	}

	/**
	 * 获取对象元数据
	 *
	 * @param bucketName
	 * @param objectName
	 * @return
	 * @throws CloudSDKException
	 */
	public ObjectMetadata getObjectMetadata(String bucketName, String objectName) throws CloudSDKException
	{
		requireBucketName(bucketName);
		String key = normalizeObjectName(objectName);

		HttpResponse<byte[]> response = sendBytes("HEAD",
		        bucketName,
		        key,
		        null,
		        Collections.emptyMap(),
		        HttpRequest.BodyPublishers.noBody(),
		        profile.getRequestTimeout());
		ensureSuccess("HEAD", response);

		ObjectMetadata metadata = new ObjectMetadata();
		metadata.setObjectName(objectName);
		metadata.setContentType(response.headers().firstValue("Content-Type").orElse(null));
		metadata.setContentMD5(response.headers().firstValue("Content-MD5").orElse(null));
		metadata.setContentLength(response.headers().firstValueAsLong("Content-Length").orElse(0L));
		metadata.setLastModified(parseLastModified(response.headers().firstValue("Last-Modified").orElse(null)));

		return metadata;
	}

	/**
	 * 获取上传临时凭证
	 *
	 * @param bucketName
	 * @param objectNames
	 * @param oneDurationSeconds
	 * @return
	 * @throws CloudSDKException
	 */
	public OSSTempCredential getUploadTempCredential(String bucketName, Set<String> objectNames, int oneDurationSeconds)
	        throws CloudSDKException
	{
		requireBucketName(bucketName);

		List<String> resources = new ArrayList<>();
		if (null != objectNames)
		{
			for (String objectName : objectNames)
			{
				if (StringUtils.isNotBlank(objectName))
				{
					String key = normalizeObjectName(objectName);
					resources.add("obs:*:*:object:" + bucketName + "/" + key);
				}
			}
		}

		if (resources.isEmpty())
		{
			resources.add("obs:*:*:object:" + bucketName + "/*");
		}

		OSSTempCredential tempCredential = requestTempCredential(bucketName, resources, oneDurationSeconds);
		if (null != objectNames)
		{
			tempCredential.setObjectNames(objectNames);
		}

		return tempCredential;
	}

	/**
	 * 获取上传临时凭证
	 *
	 * @param bucketName
	 * @param allowPrefixes
	 * @param oneDurationSeconds
	 * @return
	 * @throws CloudSDKException
	 */
	public OSSTempCredential getUploadTempCredential(String bucketName, String[] allowPrefixes, int oneDurationSeconds)
	        throws CloudSDKException
	{
		requireBucketName(bucketName);

		List<String> resources = new ArrayList<>();
		if (null != allowPrefixes)
		{
			for (String prefix : allowPrefixes)
			{
				if (StringUtils.isNotBlank(prefix))
				{
					String normalizedPrefix = Strings.CS.removeStart(prefix, "/");
					if (!normalizedPrefix.endsWith("*"))
					{
						normalizedPrefix += "*";
					}

					resources.add("obs:*:*:object:" + bucketName + "/" + normalizedPrefix);
				}
			}
		}

		if (resources.isEmpty())
		{
			resources.add("obs:*:*:object:" + bucketName + "/*");
		}

		return requestTempCredential(bucketName, resources, oneDurationSeconds);
	}

	/**
	 * 生成预签名下载地址
	 *
	 * @param bucketName
	 * @param objectName
	 * @param signExpired
	 * @return
	 * @throws CloudSDKException
	 */
	public URL genPresignedDownloadUrl(String bucketName, String objectName, long signExpired) throws CloudSDKException
	{
		requireBucketName(bucketName);
		String key = normalizeObjectName(objectName);

		OBSRequestTarget target = buildTarget(bucketName, key, null);
		Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		if (StringUtils.isNotBlank(profile.getSecurityToken()))
		{
			headers.put(HuaweiOBSConstants.X_AMZ_SECURITY_TOKEN, profile.getSecurityToken());
		}

		URI signedUri = OBSV4Signer.getInstance().presign("GET", target.getUri(), headers, credential, toPresignExpires(signExpired));

		return toUrl(signedUri);
	}

	/**
	 * 生成预签名上传地址
	 *
	 * @param bucketName
	 * @param objectName
	 * @param signExpired
	 * @param contentMd5
	 * @return
	 * @throws CloudSDKException
	 */
	public URL genPresignedUploadUrl(String bucketName, String objectName, long signExpired, String contentMd5) throws CloudSDKException
	{
		return genPresignedUploadUrl(bucketName, objectName, signExpired, contentMd5, null);
	}

	/**
	 * 生成预签名上传地址
	 *
	 * @param bucketName
	 * @param objectName
	 * @param signExpired
	 * @param contentMd5
	 * @param headerMap
	 * @return
	 * @throws CloudSDKException
	 */
	public URL genPresignedUploadUrl(String bucketName, String objectName, long signExpired, String contentMd5,
	        Map<String, String> headerMap) throws CloudSDKException
	{
		requireBucketName(bucketName);
		String key = normalizeObjectName(objectName);

		OBSRequestTarget target = buildTarget(bucketName, key, null);
		Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		if (null != headerMap)
		{
			headerMap.forEach((name, value) -> {
				if (StringUtils.isNotBlank(name))
				{
					headers.put(name.trim(), null == value ? "" : value.trim());
				}
			});
		}
		if (StringUtils.isNotBlank(contentMd5))
		{
			headers.put(HuaweiOBSConstants.CONTENT_MD5, contentMd5.trim());
		}
		if (StringUtils.isNotBlank(profile.getSecurityToken()))
		{
			headers.put(HuaweiOBSConstants.X_AMZ_SECURITY_TOKEN, profile.getSecurityToken());
		}

		URI signedUri = OBSV4Signer.getInstance().presign("PUT", target.getUri(), headers, credential, toPresignExpires(signExpired));

		return toUrl(signedUri);
	}

	/**
	 * 关闭客户端
	 */
	public void close()
	{
		closed = true;
		LOG.info("Shutdown obs client successfully.");
	}

	/**
	 * 是否关闭
	 *
	 * @return
	 */
	public boolean isClosed()
	{
		return closed;
	}

	private OSSTempCredential requestTempCredential(String bucketName, List<String> resources, int durationSeconds) throws CloudSDKException
	{
		String agencyName = resolveAgencyName(profile);
		String domainId = resolveDomainId(profile);
		String domainName = profile.getDomainName();
		if (StringUtils.isBlank(agencyName))
		{
			throw new CloudSDKException("Agency name is null.");
		}
		if (StringUtils.isBlank(domainId) && StringUtils.isBlank(domainName))
		{
			throw new CloudSDKException("Domain id or domain name is null.");
		}

		int duration = durationSeconds <= 0 ? 900 : durationSeconds;
		Map<String, Object> assumeRole = new LinkedHashMap<>();
		assumeRole.put("agency_name", agencyName);
		if (StringUtils.isNotBlank(domainId))
		{
			assumeRole.put("domain_id", domainId);
		}
		if (StringUtils.isNotBlank(domainName))
		{
			assumeRole.put("domain_name", domainName);
		}
		assumeRole.put("duration_seconds", duration);
		if (StringUtils.isNotBlank(profile.getRoleSessionName()))
		{
			assumeRole.put("session_user", Map.of("name", profile.getRoleSessionName()));
		}

		Map<String, Object> statement = new LinkedHashMap<>();
		statement.put("Effect", "Allow");
		statement.put("Action", List.of("obs:object:PutObject"));
		statement.put("Resource", resources);

		Map<String, Object> policy = new LinkedHashMap<>();
		policy.put("Version", "1.1");
		policy.put("Statement", List.of(statement));

		Map<String, Object> assumption = new LinkedHashMap<>();
		assumption.put("methods", List.of("assume_role"));
		assumption.put("assume_role", assumeRole);
		assumption.put("policy", policy);

		Map<String, Object> body = Map.of("auth", Map.of("identity", assumption));

		String requestBody;
		try
		{
			requestBody = JSONUtils.toJSONString(body);
		}
		catch (JSONException e)
		{
			throw new CloudSDKException("Serialize STS request failed.", e);
		}

		String stsEndpoint = resolveStsEndpoint(profile);
		URI stsUri = URI.create(stsEndpoint + HuaweiOBSConstants.STS_PATH);
		String host = formatHost(stsUri);

		DefaultHttpRequest signedRequest = DefaultHttpRequest.builder()
		        .name("CreateTemporaryAccessKeyByAgency")
		        .endpoint(stsEndpoint)
		        .path(HuaweiOBSConstants.STS_PATH)
		        .httpMethod(kong.unirest.core.HttpMethod.POST)
		        .contentType(MediaType.APPLICATION_JSON)
		        .header("host", host)
		        .stringBody(requestBody)
		        .build();

		Map<String, String> authHeaders = AKSKSigner.getInstance().sign(signedRequest, credential);
		Map<String, String> requestHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		requestHeaders.putAll(signedRequest.getHeaders());
		requestHeaders.putAll(authHeaders);
		requestHeaders.put(HuaweiOBSConstants.CONTENT_TYPE, MediaType.APPLICATION_JSON);

		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(stsUri)
		        .timeout(Duration.ofMillis(Math.max(1L, profile.getRequestTimeout())))
		        .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8));
		requestHeaders.forEach((name, value) -> {
			if (!"host".equalsIgnoreCase(name) && !"content-length".equalsIgnoreCase(name))
			{
				requestBuilder.header(name, value);
			}
		});

		HttpResponse<byte[]> response;
		try
		{
			response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofByteArray());
		}
		catch (IOException e)
		{
			throw new CloudSDKException("Request temporary credential failed.", e);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new CloudSDKException("Request temporary credential interrupted.", e);
		}

		ensureSuccess("POST", response);

		StsResponse stsResponse;
		try
		{
			stsResponse = JSONUtils.parse(bodyAsString(response.body()), StsResponse.class);
		}
		catch (JSONException e)
		{
			throw new CloudSDKException("Parse temporary credential response failed.", e);
		}

		if (null == stsResponse || null == stsResponse.getCredential())
		{
			throw new CloudSDKException("Temporary credential response is empty.");
		}

		StsCredential stsCredential = stsResponse.getCredential();
		long now = System.currentTimeMillis();
		long expiredTime = parseExpiredTime(stsCredential.getExpiresAt(), now, duration);

		OSSTempCredential tempCredential = new OSSTempCredential();
		tempCredential.setSecretId(stsCredential.getAccess());
		tempCredential.setSecretKey(stsCredential.getSecret());
		tempCredential.setToken(stsCredential.getSecuritytoken());
		tempCredential.setStartTime(now);
		tempCredential.setExpiredTime(expiredTime);
		tempCredential.setBucketName(bucketName);
		tempCredential.setRegion(profile.getRegion());

		return tempCredential;
	}

	private HttpResponse<byte[]> sendBytes(String method, String bucketName, String objectName, Map<String, String> queryParams,
	        Map<String, String> headers, HttpRequest.BodyPublisher bodyPublisher, int timeoutMillis) throws CloudSDKException
	{
		OBSRequestTarget target = buildTarget(bucketName, objectName, queryParams);
		HttpRequest request = buildSignedHttpRequest(method, target, headers, bodyPublisher, timeoutMillis);

		try
		{
			return httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
		}
		catch (IOException e)
		{
			throw new CloudSDKException("OBS request execution failed.", e);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new CloudSDKException("OBS request interrupted.", e);
		}
	}

	private HttpRequest buildSignedHttpRequest(String method, OBSRequestTarget target, Map<String, String> headers,
	        HttpRequest.BodyPublisher bodyPublisher, int timeoutMillis)
	{
		Instant requestTime = Instant.now();

		Map<String, String> headersToSign = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		headersToSign.put("host", target.getHost());
		headersToSign.put("date", HuaweiOBSConstants.HTTP_DATE_FORMATTER.format(requestTime));
		if (null != headers)
		{
			headersToSign.putAll(headers);
		}
		if (StringUtils.isNotBlank(profile.getSecurityToken())
		        && !headersToSign.keySet().stream().anyMatch(name -> name.equalsIgnoreCase(HuaweiOBSConstants.X_AMZ_SECURITY_TOKEN)))
		{
			headersToSign.put(HuaweiOBSConstants.X_AMZ_SECURITY_TOKEN, profile.getSecurityToken());
		}

		Map<String, String> signedHeaders = OBSV4Signer.getInstance()
		        .signHeaders(method, target.getUri(), headersToSign, credential, requestTime);

		HttpRequest.Builder builder = HttpRequest.newBuilder(target.getUri())
		        .timeout(Duration.ofMillis(Math.max(1L, timeoutMillis)))
		        .method(method, bodyPublisher);
		signedHeaders.forEach((name, value) -> {
			if (!"host".equalsIgnoreCase(name) && !"content-length".equalsIgnoreCase(name))
			{
				builder.header(name, value);
			}
		});

		return builder.build();
	}

	private OBSRequestTarget buildTarget(String bucketName, String objectName, Map<String, String> queryParams)
	{
		String normalizedObjectName = Strings.CS.removeStart(objectName == null ? "" : objectName, "/");
		String encodedObjectName = encodePath(normalizedObjectName);

		boolean pathStyle = !canUseVirtualHost(bucketName);
		String host;
		String path;
		if (pathStyle)
		{
			host = formatHost(endpointUri);
			path = "/" + SignUtils.urlEncode(bucketName, false);
			if (!encodedObjectName.isEmpty())
			{
				path += "/" + encodedObjectName;
			}
		}
		else
		{
			String endpointHost = endpointUri.getHost();
			if (!endpointHost.toLowerCase(Locale.ROOT).startsWith(bucketName.toLowerCase(Locale.ROOT) + "."))
			{
				host = bucketName + "." + formatHost(endpointUri);
			}
			else
			{
				host = formatHost(endpointUri);
			}
			path = "/" + encodedObjectName;
		}

		String rawQuery = encodeQuery(queryParams);
		String uriString = endpointUri.getScheme() + "://" + host + path;
		if (!rawQuery.isEmpty())
		{
			uriString += "?" + rawQuery;
		}

		try
		{
			return new OBSRequestTarget(new URI(uriString), host);
		}
		catch (URISyntaxException e)
		{
			throw new IllegalArgumentException("Invalid OBS request URI: " + uriString, e);
		}
	}

	private boolean canUseVirtualHost(String bucketName)
	{
		if (profile.isPathStyle())
		{
			return false;
		}

		String host = endpointUri.getHost();
		if (null == host)
		{
			return false;
		}

		String lowerHost = host.toLowerCase(Locale.ROOT);
		if ("localhost".equals(lowerHost)
		        || isIpAddress(lowerHost)
		            || !HuaweiOBSConstants.BUCKET_NAME_PATTERN.matcher(bucketName).matches())
		{
			return false;
		}

		// 已经配置为桶域名的Endpoint不再重复拼接桶名。
		return true;
	}

	private boolean isIpAddress(String host)
	{
		return host.matches("\\d{1,3}(\\.\\d{1,3}){3}") || host.contains(":");
	}

	private String encodePath(String objectName)
	{
		if (StringUtils.isEmpty(objectName))
		{
			return "";
		}

		String[] segments = objectName.split("/", -1);
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < segments.length; i++)
		{
			if (i > 0)
			{
				builder.append('/');
			}
			builder.append(SignUtils.urlEncode(segments[i], false));
		}

		return builder.toString();
	}

	private String encodeQuery(Map<String, String> queryParams)
	{
		if (null == queryParams || queryParams.isEmpty())
		{
			return "";
		}

		Map<String, String> sorted = new TreeMap<>();
		queryParams.forEach((key, value) -> {
			String encodedKey = SignUtils.urlEncode(key, false);
			String encodedValue = null == value ? "" : SignUtils.urlEncode(value, false);
			sorted.put(encodedKey, encodedValue);
		});

		StringBuilder builder = new StringBuilder();
		sorted.forEach((key, value) -> {
			if (builder.length() > 0)
			{
				builder.append('&');
			}
			builder.append(key);
			if (!value.isEmpty())
			{
				builder.append('=').append(value);
			}
		});

		return builder.toString();
	}

	private String formatHost(URI uri)
	{
		String host = uri.getHost();
		if (host.contains(":") && !host.startsWith("["))
		{
			host = "[" + host + "]";
		}

		int port = uri.getPort();
		if (-1 == port
		        || ("https".equalsIgnoreCase(uri.getScheme()) && 443 == port)
		            || ("http".equalsIgnoreCase(uri.getScheme()) && 80 == port))
		{
			return host;
		}

		return host + ":" + port;
	}

	private URI parseEndpoint(String endpoint) throws CloudSDKException
	{
		String normalized = endpoint.trim();
		if (!normalized.contains("://"))
		{
			normalized = "https://" + normalized;
		}

		try
		{
			URI uri = new URI(normalized);
			if (null == uri.getHost() || StringUtils.isBlank(uri.getScheme()))
			{
				throw new CloudSDKException("OBS endpoint is invalid: " + endpoint);
			}

			if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme()))
			{
				throw new CloudSDKException("OBS endpoint must use http or https: " + endpoint);
			}

			if (StringUtils.isNotBlank(uri.getPath()) && !"/".equals(uri.getPath()))
			{
				throw new CloudSDKException("OBS endpoint must not contain a path: " + endpoint);
			}

			if (null != uri.getRawQuery() || null != uri.getRawFragment())
			{
				throw new CloudSDKException("OBS endpoint must not contain query or fragment: " + endpoint);
			}

			return uri;
		}
		catch (URISyntaxException e)
		{
			throw new CloudSDKException("OBS endpoint is invalid: " + endpoint, e);
		}
	}

	private static ICredential toCredential(HuaweiOSSProfile profile)
	{
		ICredential credential = new ICredential();
		credential.setAccessKey(profile.getAccessKey());
		credential.setSecretKey(profile.getSecretKey());
		return credential;
	}

	private void requireBucketName(String bucketName) throws CloudSDKException
	{
		if (StringUtils.isBlank(bucketName))
		{
			throw new CloudSDKException("Bucket name is null.");
		}
	}

	private String normalizeObjectName(String objectName) throws CloudSDKException
	{
		if (StringUtils.isBlank(objectName))
		{
			throw new CloudSDKException("Object name is null.");
		}

		return Strings.CS.removeStart(objectName, "/");
	}

	private void ensureSuccess(String method, HttpResponse<?> response) throws CloudSDKException
	{
		int statusCode = response.statusCode();
		if (statusCode >= 200 && statusCode < 300)
		{
			return;
		}

		byte[] body = response.body() instanceof byte[] bytes ? bytes : new byte[0];
		throw createExceptionFromXml(statusCode, bodyAsString(body), response);
	}

	private CloudSDKException createException(String method, HttpResponse<byte[]> response)
	{
		return createExceptionFromXml(response.statusCode(), bodyAsString(response.body()), response);
	}

	private CloudSDKException createExceptionFromXml(int statusCode, String body, HttpResponse<?> response)
	{
		Map<String, String> xmlElements = HuaweiOBSXmlUtils.parseErrorXml(body);
		String errorCode = xmlElements.get("Code");
		String errorMessage = xmlElements.get("Message");
		String requestId = xmlElements.get("RequestId");
		if (StringUtils.isBlank(requestId))
		{
			requestId = response.headers().firstValue("x-obs-request-id").orElse(null);
		}
		if (StringUtils.isBlank(requestId))
		{
			requestId = response.headers().firstValue("x-amz-request-id").orElse(null);
		}

		StringBuilder message = new StringBuilder("OBS request failed, status is ").append(statusCode);
		if (StringUtils.isNotBlank(errorCode))
		{
			message.append(", error code is ").append(errorCode);
		}
		if (StringUtils.isNotBlank(errorMessage))
		{
			message.append(", message is ").append(errorMessage);
		}
		else if (StringUtils.isNotBlank(body))
		{
			String conciseBody = body.length() > 1024 ? body.substring(0, 1024) : body;
			message.append(", response body is ").append(conciseBody);
		}
		if (StringUtils.isNotBlank(requestId))
		{
			message.append(", request id is ").append(requestId);
		}

		String code = StringUtils.isBlank(errorCode) ? "OBS_REQUEST_FAILED" : errorCode;
		return new CloudSDKException(code, message.toString());
	}

	private String bodyAsString(byte[] body)
	{
		return null == body ? "" : new String(body, StandardCharsets.UTF_8);
	}

	private LocalDateTime parseLastModified(String value)
	{
		if (StringUtils.isBlank(value))
		{
			return null;
		}

		try
		{
			Instant instant = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
			return LocalDateTimeUtils.toLocalDateTime(java.util.Date.from(instant));
		}
		catch (DateTimeParseException e)
		{
			LOG.warn("Parse Last-Modified failed, value is {}.", value);
			return null;
		}
	}

	private long parseExpiredTime(String expiresAt, long defaultStartTime, int durationSeconds)
	{
		if (StringUtils.isNotBlank(expiresAt))
		{
			try
			{
				return Instant.parse(expiresAt).toEpochMilli();
			}
			catch (DateTimeParseException e)
			{
				try
				{
					return OffsetDateTime.parse(expiresAt).toInstant().toEpochMilli();
				}
				catch (DateTimeParseException ignored)
				{
					LOG.warn("Parse STS expires_at failed, value is {}.", expiresAt);
				}
			}
		}

		return defaultStartTime + durationSeconds * 1000L;
	}

	private String getContentType(String objectName, File file)
	{
		String name = StringUtils.isNotBlank(objectName) ? objectName : (null == file ? "" : file.getName());
		int index = name.lastIndexOf('.');
		if (index >= 0 && index + 1 < name.length())
		{
			String extension = name.substring(index + 1).toLowerCase(Locale.ROOT);
			return HuaweiOBSConstants.MIME_TYPES.getOrDefault(extension, HuaweiOBSConstants.DEFAULT_CONTENT_TYPE);
		}

		return HuaweiOBSConstants.DEFAULT_CONTENT_TYPE;
	}

	private String md5AsBase64(byte[] data) throws CloudSDKException
	{
		try
		{
			MessageDigest digest = MessageDigest.getInstance("MD5");
			return Base64.getEncoder().encodeToString(digest.digest(data));
		}
		catch (NoSuchAlgorithmException e)
		{
			throw new CloudSDKException("MD5 algorithm is unavailable.", e);
		}
	}

	private String resolveAgencyName(HuaweiOSSProfile profile)
	{
		if (StringUtils.isNotBlank(profile.getAgencyName()))
		{
			return profile.getAgencyName().trim();
		}

		String[] roleArnParts = splitRoleArn(profile.getRoleArn());
		if (roleArnParts.length >= 5 && StringUtils.isNotBlank(roleArnParts[4]))
		{
			return roleArnParts[4].trim();
		}

		return roleArnParts.length > 0 ? roleArnParts[roleArnParts.length - 1].trim() : null;
	}

	private String resolveDomainId(HuaweiOSSProfile profile)
	{
		if (StringUtils.isNotBlank(profile.getDomainId()))
		{
			return profile.getDomainId().trim();
		}

		String[] roleArnParts = splitRoleArn(profile.getRoleArn());
		if (roleArnParts.length >= 3 && StringUtils.isNotBlank(roleArnParts[2]))
		{
			return roleArnParts[2].trim();
		}

		return null;
	}

	private String[] splitRoleArn(String roleArn)
	{
		if (StringUtils.isBlank(roleArn))
		{
			return new String[0];
		}

		return roleArn.trim().split(":", -1);
	}

	private String resolveStsEndpoint(HuaweiOSSProfile profile)
	{
		String endpoint = profile.getStsEndpoint();
		if (StringUtils.isBlank(endpoint))
		{
			if (StringUtils.isNotBlank(profile.getRegion()))
			{
				endpoint = "https://iam." + profile.getRegion().trim() + ".myhuaweicloud.com";
			}
			else
			{
				endpoint = "https://iam.myhuaweicloud.com";
			}
		}
		else
		{
			endpoint = endpoint.trim();
			if (!endpoint.contains("://"))
			{
				endpoint = "https://" + endpoint;
			}
		}

		while (endpoint.endsWith("/"))
		{
			endpoint = endpoint.substring(0, endpoint.length() - 1);
		}

		return endpoint;
	}

	private long toPresignExpires(long signExpiredMs)
	{
		if (signExpiredMs <= 0)
		{
			return 300L;
		}

		return Math.max(1L, (signExpiredMs + 999L) / 1000L);
	}

	private URL toUrl(URI uri) throws CloudSDKException
	{
		try
		{
			return uri.toURL();
		}
		catch (IOException e)
		{
			throw new CloudSDKException("Convert presigned URI to URL failed.", e);
		}
	}
}
