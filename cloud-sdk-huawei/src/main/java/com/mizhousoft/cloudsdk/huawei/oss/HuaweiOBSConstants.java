package com.mizhousoft.cloudsdk.huawei.oss;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 华为OBS协议常量
 *
 * @version
 */
public final class HuaweiOBSConstants
{
	/**
	 * 请求内容SHA256头
	 */
	public static final String X_AMZ_CONTENT_SHA256 = "x-amz-content-sha256";

	/**
	 * 请求时间头
	 */
	public static final String X_AMZ_DATE = "x-amz-date";

	/**
	 * 临时凭证token头
	 */
	public static final String X_AMZ_SECURITY_TOKEN = "x-amz-security-token";

	/**
	 * 拷贝源对象头
	 */
	public static final String X_AMZ_COPY_SOURCE = "x-amz-copy-source";

	/**
	 * 拷贝元数据策略头
	 */
	public static final String X_AMZ_METADATA_DIRECTIVE = "x-amz-metadata-directive";

	/**
	 * 内容MD5头
	 */
	public static final String CONTENT_MD5 = "Content-MD5";

	/**
	 * 内容类型头
	 */
	public static final String CONTENT_TYPE = "Content-Type";

	/**
	 * 默认内容类型
	 */
	public static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

	/**
	 * XML内容类型
	 */
	public static final String XML_CONTENT_TYPE = "application/xml";

	/**
	 * IAM临时凭证接口路径
	 */
	public static final String STS_PATH = "/v3.0/OS-CREDENTIAL/securitytokens";

	/**
	 * 批量删除对象数量上限
	 */
	public static final int DELETE_BATCH_SIZE = 1000;

	/**
	 * 桶域名正则
	 */
	public static final Pattern BUCKET_NAME_PATTERN = Pattern.compile("^[a-z0-9][a-z0-9.-]{1,61}[a-z0-9]$");

	/**
	 * HTTP日期格式化器
	 */
	public static final DateTimeFormatter HTTP_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US)
	        .withZone(ZoneOffset.UTC);

	/**
	 * 文件扩展名与MIME类型映射
	 */
	public static final Map<String, String> MIME_TYPES;

	static
	{
		Map<String, String> mimeTypes = new LinkedHashMap<>();
		mimeTypes.put("txt", "text/plain");
		mimeTypes.put("csv", "text/csv");
		mimeTypes.put("json", "application/json");
		mimeTypes.put("xml", "application/xml");
		mimeTypes.put("html", "text/html");
		mimeTypes.put("htm", "text/html");
		mimeTypes.put("css", "text/css");
		mimeTypes.put("js", "application/javascript");
		mimeTypes.put("jpg", "image/jpeg");
		mimeTypes.put("jpeg", "image/jpeg");
		mimeTypes.put("png", "image/png");
		mimeTypes.put("gif", "image/gif");
		mimeTypes.put("webp", "image/webp");
		mimeTypes.put("svg", "image/svg+xml");
		mimeTypes.put("bmp", "image/bmp");
		mimeTypes.put("pdf", "application/pdf");
		mimeTypes.put("zip", "application/zip");
		mimeTypes.put("gz", "application/gzip");
		mimeTypes.put("mp3", "audio/mpeg");
		mimeTypes.put("wav", "audio/wav");
		mimeTypes.put("mp4", "video/mp4");
		mimeTypes.put("mov", "video/quicktime");
		mimeTypes.put("avi", "video/x-msvideo");
		MIME_TYPES = Collections.unmodifiableMap(mimeTypes);
	}

	private HuaweiOBSConstants()
	{
	}
}
