package org.springblade.core.plugin.license.common.util;
import org.springframework.util.ObjectUtils;

import java.io.*;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * 获取机器信息
 */
public class GetMachineUtil {
	private static String regEx = "[\n`~!@#$%^&*()+=|_{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。， 、？]";

	/**
	 * 关闭流
	 *
	 * @param outs Closeable
	 */
	public static void close(Closeable... outs) {
		if (outs != null) {
			for (Closeable out : outs) {
				if (out != null) {
					try {
						out.close();
					} catch (Exception e) {
					}
				}
			}
		}
	}

	/**
	 * 关闭流
	 *
	 * @param bufferedReaders BufferedReader
	 */
	public static void close(BufferedReader... bufferedReaders) {
		if (bufferedReaders != null) {
			for (BufferedReader bufferedReader : bufferedReaders) {
				if (bufferedReader != null) {
					try {
						bufferedReader.close();
					} catch (Exception e) {
					}
				}
			}
		}
	}

	/**
	 * 关闭流
	 *
	 * @param inputStreams InputStream
	 */
	public static void close(InputStream... inputStreams) {
		if (inputStreams != null) {
			for (InputStream inputStream : inputStreams) {
				if (inputStream != null) {
					try {
						inputStream.close();
					} catch (Exception e) {
					}
				}
			}
		}
	}

	/**
	 * 关闭流
	 *
	 * @param fileWriters FileWriter
	 */
	public static void close(FileWriter... fileWriters) {
		if (fileWriters != null) {
			for (FileWriter fileWriter : fileWriters) {
				if (fileWriter != null) {
					try {
						fileWriter.close();
					} catch (Exception e) {
					}
				}
			}
		}
	}

	/**
	 * 执行VBS文件
	 *
	 * @param command
	 * @return
	 */
	public static String execCommand(String command) {
		String result = "";
		BufferedReader input = null;
		try {
			// 执行VBS文件
			Process process = Runtime.getRuntime().exec(command);
			input = new BufferedReader(new InputStreamReader(process.getInputStream()));
			String line;
			while ((line = input.readLine()) != null) {
				result += line;
			}
			input.close();
			process.destroy();
		} catch (Exception e) {
		} finally {
			close(input);
		}
		return result.trim();
	}

	/**
	 * 创建VBS可执行文件
	 *
	 * @param file
	 * @param vbsContent
	 * @return
	 */
	public static boolean createVBSFile(File file, String vbsContent) {
		boolean result = false;
		FileWriter fileWriter = null;
		try {
			file.deleteOnExit();
			fileWriter = new FileWriter(file);
			fileWriter.write(vbsContent);
			fileWriter.close();
			result = true;
		} catch (Exception e) {
		} finally {
			close(fileWriter);
		}
		return result;
	}

	/**
	 * 获取CPU序列号(Windows)
	 *
	 * @return
	 * @throws IOException
	 */
	public static String getWindowCPUSerialNumber() {
		String result = "";
		try {
			// 创建VBS文件
			String vbs = "Set objWMIService = GetObject(\"winmgmts:\\\\.\\root\\cimv2\")\n"
					+ "Set colItems = objWMIService.ExecQuery _ \n" + "   (\"Select * from Win32_Processor\") \n"
					+ "For Each objItem in colItems \n" + "    Wscript.Echo objItem.ProcessorId \n"
					+ "    exit for  ' do the first cpu only! \n" + "Next \n";

			File cpuTempFile = File.createTempFile("cpuTemp", ".vbs");
			if (!createVBSFile(cpuTempFile, vbs)) {
				return result;
			}
			result = execCommand("cscript //NoLogo " + cpuTempFile.getPath());
			cpuTempFile.delete();
		} catch (Exception e) {
		}
		return result.trim();
	}

	/**
	 * 获取 硬盘序列号(Windows)
	 *
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	public static String getWindowHardDiskSerialNumber() {
		String result = "";
		try {
			File hardSnTempFile = File.createTempFile("hardSnTemp", ".vbs");
			String vbs = "Set objWMIService = GetObject(\"winmgmts:\\\\.\\root\\cimv2\")\n"
					+ "Set colItems = objWMIService.ExecQuery _ \n" + "   (\"Select * from win32_physicalmedia\") \n"
					+ "For Each objItem in colItems \n" + "    Wscript.Echo objItem.SerialNumber \n"
					+ "    exit for  ' do the first cpu only! \n" + "Next \n";

			if (!createVBSFile(hardSnTempFile, vbs)) {
				return result;
			}
			result = execCommand("cscript //NoLogo " + hardSnTempFile.getPath());
			hardSnTempFile.delete();
		} catch (Exception e) {
		}
		return result.trim();
	}

	/**
	 * bois版本号(linux)
	 * 注：linux上 如果想获取的话  需要root用户来执行 ；如果使用普通用户 执行的话  需要输入当前用户的密码（普通用户不支持dmidecode命令 因为没权限）
	 *
	 * @return
	 */
	public static String getLinuxBoisVersion() {
		String result = "";
		try {
			result = execCommand("dmidecode -s bios-version");
			if (!ObjectUtils.isEmpty(result)) {
				result = result.replace("-", "").replace(".", "");
			}
		} catch (Exception e) {
		}
		return result;
	}


	/**
	 * 获取系统序列号(linux)
	 * 注：linux上 如果想获取的话  需要root用户来执行 ；如果使用普通用户 执行的话  需要输入当前用户的密码（普通用户不支持dmidecode命令 因为没权限）
	 *
	 * @return
	 */
	public static String getLinuxSystemUUID() {
		String result = "";
		try {
			result = execCommand("dmidecode -s system-uuid");
			if (!ObjectUtils.isEmpty(result)) {
				result = result.replace("-", "");
			}
		} catch (Exception e) {
		}
		return result;
	}


	/**
	 * 获取CPU序列号(Mac)
	 *
	 * @return
	 * @throws IOException
	 */
	public static String getMacCPUSerialNumber() {
		Scanner sc = null;
		try {
			Process process = Runtime.getRuntime().exec(new String[]{"system_profiler", "SPHardwareDataType", "Serial", "Number"});
			process.getOutputStream().close();
			sc = new Scanner(process.getInputStream());
			sc.next();
			return sc.next();
		} catch (IOException e) {
		} finally {
			close(sc);
		}
		return "";
	}

	/**
	 * 获取 硬盘序列号(Mac)
	 *
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	public static String getMacHardDiskSerialNumber() {
		Scanner sc = null;
		try {
			Process process = Runtime.getRuntime().exec(new String[]{"system_profiler", "SPStorageDataType", "Volume", "UUID"});
			process.getOutputStream().close();
			sc = new Scanner(process.getInputStream());
			sc.next();
			return sc.next();
		} catch (IOException e) {
		} finally {
			close(sc);
		}
		return "";
	}


	/**
	 * 获取机器码
	 * 注意：key1, key2的说明，对于不同操作系统使用的数据不一样，顺序不能错乱，建议使用不带参数的方法，自动获取。
	 *
	 * @param key1 linux:systemUuid, window:cpuSN
	 * @param key2 linux:boisVer, window:hardDisk
	 * @return
	 * @throws IOException
	 */
	public static String getMachineKey(String key1, String key2) {
		return deleteSpiceStr(String.format("%smq%s", key1, key2)).toUpperCase();
	}


	/**
	 * 获取机器的相关序列号
	 *
	 * @return
	 */
	public static String getMachineKey() {
		// 获取系统信息
		String property = System.getProperty("os.name").toLowerCase();
		String key = "";
		if (property.contains("window")) {
			String cpuSn = getWindowCPUSerialNumber();
			String hdSn = getWindowHardDiskSerialNumber();
			if (!ObjectUtils.isEmpty(cpuSn) && !ObjectUtils.isEmpty(hdSn)) {
				key = String.format("%smq%s", cpuSn, hdSn).toUpperCase();
			} else {
				key = getMacAddress();
			}
		} else if (property.contains("linux")) {
			String uuid = getLinuxSystemUUID();
			String boisVer = getLinuxBoisVersion();
			if (!ObjectUtils.isEmpty(uuid) && !ObjectUtils.isEmpty(boisVer)) {
				key = String.format("%smq%s", uuid, boisVer).toUpperCase();
			} else {
				key = getMacAddress();
			}
		} else if (property.contains("mac")) {
			String cpuSn = getMacCPUSerialNumber();
			String hdSn = getMacHardDiskSerialNumber();
			if (!ObjectUtils.isEmpty(cpuSn) && !ObjectUtils.isEmpty(hdSn)) {
				key = String.format("%smq%s", cpuSn, hdSn).toUpperCase();
			} else {
				key = getMacAddress();
			}
		}
		if (key == null || key.length() == 0) {
			throw new RuntimeException("机器码获取失败");
		}
		String sn = deleteSpiceStr(key);
		if (sn.length() > 256) {
			sn = sn.substring(0, 256);
		}
		return sn;
	}

	/**
	 * 删除特殊字符
	 *
	 * @param key
	 * @return
	 */
	public static String deleteSpiceStr(String key) {
		Pattern p = Pattern.compile(regEx);
		Matcher m = p.matcher(key);//这里把想要替换的字符串传进来
		return m.replaceAll("").trim();
	}

	/**
	 * 获取mac地址
	 *
	 * @return mac 列表
	 */
	public static String getMacAddress() {
		ArrayList<String> list = new ArrayList<>();
		StringBuilder sb = new StringBuilder();
		try {
			Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
			while (en.hasMoreElements()) {
				NetworkInterface iface = en.nextElement();
				List<InterfaceAddress> addrs = iface.getInterfaceAddresses();
				for (InterfaceAddress addr : addrs) {
					InetAddress ip = addr.getAddress();
					//本地的不要
					if (ip.isLinkLocalAddress()) {
						continue;
					}
					NetworkInterface network = NetworkInterface.getByInetAddress(ip);
					if (network == null) {
						continue;
					}
					byte[] mac = network.getHardwareAddress();
					if (mac == null) {
						continue;
					}

					sb.delete(0, sb.length());
					for (int i = 0; i < mac.length; i++) {
						sb.append(String.format("%02X", mac[i]));
					}
					if (!list.contains(sb.toString())) {
						list.add(sb.toString());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if (list != null && list.size() > 0) {
			StringBuffer buffer = new StringBuffer();
			for (int i = 0; i < list.size(); i++) {
				buffer.append(list.get(i));
			}
			return buffer.toString();
		}
		return "";
	}

}
