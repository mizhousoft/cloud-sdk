package com.mizhousoft.cloudsdk.huawei.oss;

import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mizhousoft.cloudsdk.CloudSDKException;

/**
 * 华为OBS XML工具
 *
 * @version
 */
public final class HuaweiOBSXmlUtils
{
	private static final Logger LOG = LoggerFactory.getLogger(HuaweiOBSXmlUtils.class);

	private HuaweiOBSXmlUtils()
	{
	}

	/**
	 * 解析OBS错误响应
	 *
	 * @param xml XML内容
	 * @return 错误响应字段
	 */
	public static Map<String, String> parseErrorXml(String xml)
	{
		Map<String, String> elements = new HashMap<>(4);
		if (StringUtils.isBlank(xml))
		{
			return elements;
		}

		XMLStreamReader reader = null;
		try
		{
			XMLInputFactory factory = XMLInputFactory.newFactory();
			factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
			factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

			reader = factory.createXMLStreamReader(new StringReader(xml));
			while (reader.hasNext())
			{
				int event = reader.next();
				if (event != XMLStreamConstants.START_ELEMENT)
				{
					continue;
				}

				String elementName = reader.getLocalName();
				if (("Code".equals(elementName) || "Message".equals(elementName) || "RequestId".equals(elementName))
				        && !elements.containsKey(elementName))
				{
					String value = reader.getElementText();
					elements.put(elementName, null == value ? "" : value.trim());
				}
			}
		}
		catch (XMLStreamException | IllegalArgumentException e)
		{
			LOG.debug("Parse OBS error XML failed.", e);
		}
		finally
		{
			if (null != reader)
			{
				try
				{
					reader.close();
				}
				catch (XMLStreamException e)
				{
					LOG.debug("Close OBS XML stream reader failed.", e);
				}
			}
		}

		return elements;
	}

	/**
	 * 构建批量删除对象XML
	 *
	 * @param objectNames 对象名集合
	 * @return XML内容
	 * @throws CloudSDKException 构建XML失败
	 */
	public static String buildDeleteObjectsXml(Collection<String> objectNames) throws CloudSDKException
	{
		StringWriter stringWriter = new StringWriter(128 + objectNames.size() * 48);
		XMLStreamWriter writer = null;
		try
		{
			XMLOutputFactory factory = XMLOutputFactory.newFactory();
			writer = factory.createXMLStreamWriter(stringWriter);
			writer.writeStartDocument(StandardCharsets.UTF_8.name(), "1.0");
			writer.writeStartElement("Delete");
			writer.writeStartElement("Quiet");
			writer.writeCharacters("false");
			writer.writeEndElement();

			for (String objectName : objectNames)
			{
				if (StringUtils.isBlank(objectName))
				{
					continue;
				}

				writer.writeStartElement("Object");
				writer.writeStartElement("Key");
				writer.writeCharacters(Strings.CS.removeStart(objectName, "/"));
				writer.writeEndElement();
				writer.writeEndElement();
			}

			writer.writeEndElement();
			writer.writeEndDocument();
			writer.flush();

			return stringWriter.toString();
		}
		catch (XMLStreamException e)
		{
			throw new CloudSDKException("Build delete objects XML failed.", e);
		}
		finally
		{
			if (null != writer)
			{
				try
				{
					writer.close();
				}
				catch (XMLStreamException e)
				{
					LOG.debug("Close OBS XML stream writer failed.", e);
				}
			}
		}
	}
}
