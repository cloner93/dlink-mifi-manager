package ir.milad.dlinkmifi.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModemParserTest {

    @Test
    fun parsesLiveDashboardPayload() {
        val raw = """
            cb("<deviceinfo><batteryPercent>70%</batteryPercent><functionTimes>02:46:34</functionTimes><hotcount>2</hotcount><hwVersion>A3</hwVersion><imei>350000000000001</imei><imsi></imsi><ipAddress>10.0.0.10</ipAddress><issim>true</issim><macAddress>AA:BB:CC:DD:EE:01</macAddress><networkType>IR-MCI  4G</networkType><networkmask>255.255.255.0</networkmask><strengthDbm>-82dBm</strengthDbm><strengthLevel>5</strengthLevel><swVersion>2.0ME</swVersion><wifihotname>dlink_DWR-930M_TEST</wifihotname><wifisafetype>WPA2-PSK</wifisafetype><sn>SN0000000001</sn> <dashSinr>13</dashSinr><dashBand>3 </dashBand><dashIccid>89980000000000000001</dashIccid></deviceinfo>")
        """.trimIndent()

        val parsed = ModemParser.parseDashboard(raw)
        assertEquals(70, parsed.batteryLevel)
        assertEquals("70%", parsed.batteryPercentText)
        assertEquals("02:46:34", parsed.uptime)
        assertEquals(2, parsed.connectedClients)
        assertEquals("IR-MCI 4G", parsed.networkType)
        assertEquals("-82dBm", parsed.strengthDbm)
        assertEquals(5, parsed.strengthLevel)
        assertEquals("13", parsed.sinr)
        assertEquals("3", parsed.band)
        assertEquals("dlink_DWR-930M_TEST", parsed.wifiSsid)
        assertEquals("10.0.0.10", parsed.wanIp)
        assertTrue(parsed.hasSim)
    }

    @Test
    fun parsesInternetConnectionPayload() {
        val raw = """cb("<blog><isDataOpen>true</isDataOpen><isRoaming>false</isRoaming><issim>true</issim><netType>2</netType></blog>")"""
        val info = ModemParser.parseInternetConnection(raw)
        assertTrue(info.isDataOpen)
        assertFalse(info.isRoaming)
        assertTrue(info.hasSim)
        assertEquals(NetworkMode.AUTO_4G, info.netMode)
    }

    @Test
    fun parsesTrafficStatsPayload() {
        val raw = """cb("<com.linsx.webserver.utils.StatisticsInfo><m__ip>676.414MB</m__ip><mac__address>128.208MB</mac__address><speed>0.0K/s</speed><sumstatis>804.623MB</sumstatis></com.linsx.webserver.utils.StatisticsInfo>")"""
        val stats = ModemParser.parseTrafficStats(raw)
        assertTrue(stats.hasSim)
        assertEquals("676.414MB", stats.downloaded)
        assertEquals("128.208MB", stats.uploaded)
        assertEquals("0.0K/s", stats.speed)
        assertEquals("804.623MB", stats.total)
    }

    @Test
    fun parsesConnectedDevicesPayload() {
        val raw = """cb("<com.linsx.webserver.ConnectInfo><Items><Item><m__ip>192.168.0.4</m__ip><mac__address>22:33:44:55:66:77</mac__address></Item><Item><m__ip>192.168.0.3</m__ip><mac__address>44:55:66:77:88:99</mac__address></Item></Items></com.linsx.webserver.ConnectInfo>")"""
        val devices = ModemParser.parseConnectedDevices(raw)
        assertEquals(2, devices.size)
        assertEquals("192.168.0.4", devices[0].ip)
        assertEquals("22:33:44:55:66:77", devices[0].mac)
        assertEquals("192.168.0.3", devices[1].ip)
    }

    @Test
    fun parsesPersianSmsListAndExtractsUssdCodes() {
        val raw = """
            cb({
            	"curPage":	1,
            	"startRowNum":	5,
            	"endRowNum":	0,
            	"recordsPerpage":	6,
            	"totalRecords":	74,
            	"totalPage":	13,
            	"data":	[{
            			"smsContent":	"اطلاع از وضعیت بسته\n*100*10#\nافزایش اعتبار\n*10*12#",
            			"phoneNumber":	"HAMRAHAVAL2",
            			"smsDate":	"2025-02-04 12:27:24",
            			"messageid":	1,
            			"classid":	1,
            			"singleCount":	"1",
            			"smstype":	"1"
            		}]
            })
        """.trimIndent()

        val page = ModemParser.parseSmsPage(raw)
        assertEquals(1, page.curPage)
        assertEquals(74, page.totalRecords)
        assertEquals(13, page.totalPage)
        assertEquals(1, page.data.size)
        assertEquals("HAMRAHAVAL2", page.data[0].phoneNumber)

        val codes = ModemParser.extractUssdCodes(page.data[0].smsContent)
        assertEquals(listOf("*100*10#", "*10*12#"), codes)
    }

    @Test
    fun parsesUssdReplyState() {
        val raw = """cb({"state":"Etebar shoma 15000 Rial ast."})"""
        assertEquals("Etebar shoma 15000 Rial ast.", ModemParser.parseStateString(raw))
    }

    @Test
    fun parsesWifiSettingsPayload() {
        val raw = """cb("<com.linsx.webserver.utils.WifiInfo><m__ip>dlink_DWR-930M_TEST</m__ip><mac__address>MySecret123</mac__address><bandtype>0</bandtype><iswifihot>1</iswifihot><maxnum>3</maxnum><wifitype>1</wifitype><isHide>false</isHide><isClose>false</isClose></com.linsx.webserver.utils.WifiInfo>")"""
        val info = ModemParser.parseWifiSettings(raw)
        assertEquals("dlink_DWR-930M_TEST", info.ssid)
        assertEquals("MySecret123", info.password)
        assertEquals(3, info.maxClients)
        assertEquals("1", info.isBroadcast)
        assertEquals(0, info.bandType)
        assertEquals(1, info.wifiType)
        assertFalse(info.isHidden)
    }

    @Test
    fun validatesWifiCredentialsAgainstFirmwareRules() {
        assertNull(ModemParser.validateWifiCredentials("dlink_DWR-930M", "Pass1234"))
        assertNotNull(ModemParser.validateWifiCredentials("", "Pass1234"))
        assertNotNull(ModemParser.validateWifiCredentials("My Wifi", "Pass1234"))
        assertNotNull(ModemParser.validateWifiCredentials("dlink_930M", "short"))
        assertNotNull(ModemParser.validateWifiCredentials("dlink_930M", "Pass 1234"))
        assertNotNull(ModemParser.validateWifiCredentials("dlink_930M", "Pass\"1234"))
        assertNotNull(ModemParser.validateWifiCredentials("وای‌فای", "Pass1234"))
    }

    @Test
    fun parsesMacFilterAndValidatesMacAddresses() {
        val emptyRaw = """cb("<blog><allMac></allMac><issim>false</issim><macStatus>0</macStatus></blog>")"""
        val emptyFilter = ModemParser.parseMacFilter(emptyRaw)
        assertFalse(emptyFilter.isDenyEnabled)
        assertTrue(emptyFilter.blockedMacs.isEmpty())

        val denyRaw = """cb("<blog><allMac>22:33:44:55:66:77,40:4d:8e:6d:80:7d</allMac><issim>true</issim><macStatus>2</macStatus></blog>")"""
        val denyFilter = ModemParser.parseMacFilter(denyRaw)
        assertTrue(denyFilter.isDenyEnabled)
        assertEquals(listOf("22:33:44:55:66:77", "40:4d:8e:6d:80:7d"), denyFilter.blockedMacs)

        assertNull(ModemParser.validateMacAddress("40:4D:8E:6D:80:7D"))
        assertNotNull(ModemParser.validateMacAddress("00:00:00:00:00:00"))
        assertNotNull(ModemParser.validateMacAddress("ff:ff:ff:ff:ff:ff"))
        assertNotNull(ModemParser.validateMacAddress("01:00:5e:00:00:01"))
        assertNotNull(ModemParser.validateMacAddress("bad-mac"))
    }

    @Test
    fun buildsEscapedWifiQrAndEvaluatesBatteryAlertsWithHysteresis() {
        val qr = ModemParser.buildWifiQrPayload("My;Wifi:1", "Pass,123", isHidden = true)
        assertEquals("""WIFI:T:WPA;S:My\;Wifi\:1;P:Pass\,123;H:true;;""", qr)

        // Low alert triggers once, holds in LOW, resets only at threshold + 3
        val (z1, e1) = BatteryAlertEvaluator.determineNextZone(19, "NORMAL", true, 20, true, 95)
        assertEquals("LOW", z1)
        assertNotNull(e1)

        val (z2, e2) = BatteryAlertEvaluator.determineNextZone(21, z1, true, 20, true, 95)
        assertEquals("LOW", z2)
        assertNull(e2)

        val (z3, e3) = BatteryAlertEvaluator.determineNextZone(23, z2, true, 20, true, 95)
        assertEquals("NORMAL", z3)
        assertNull(e3)

        // High protection alert triggers once at >= 95%
        val (z4, e4) = BatteryAlertEvaluator.determineNextZone(96, z3, true, 20, true, 95)
        assertEquals("HIGH", z4)
        assertNotNull(e4)
    }
}
