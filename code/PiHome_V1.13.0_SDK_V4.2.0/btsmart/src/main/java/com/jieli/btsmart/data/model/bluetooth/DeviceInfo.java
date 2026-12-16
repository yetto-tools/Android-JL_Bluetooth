package com.jieli.btsmart.data.model.bluetooth;

import com.jieli.bluetooth.bean.base.VoiceMode;
import com.jieli.bluetooth.bean.response.TargetInfoResponse;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.utils.CHexConver;

import java.util.List;

/**
 * Device info
 * <p>
 * Purpose: caches the basic information of the currently connected device
 * </p>
 *
 * @author zqjasonZhong
 * @date 2020/5/12
 */
@SuppressWarnings("UnusedReturnValue")
public class DeviceInfo {
    //Basic device information
    private int pid;        // Product ID
    private int vid;        // Vendor ID
    private int uid;        // Customer ID
    private int volume;     // Current device volume
    private int maxVol;     // Maximum device volume
    private int quantity;   // Device battery level
    private int functionMask;// Feature support mask
    private byte curFunction = -1;// Current mode
    private boolean hideNetRadio = false;//Hide internet radio
    private int sdkType; //Whether this is the standard SDK; default false means the AI SDK
    private String edrAddr; //Classic Bluetooth address

    //Device version info
    private int versionCode; //Device version code
    private String versionName;  //Device version name
    private String protocolVersion;//Protocol version
    //Used for custom version info
    private String customVersionMsg;

    //Used for server-side product information verification -
    private String authKey; //Authentication key
    private String projectCode; //Project code

    //AI platform parameters
    private int platform = -1;//AI platform type (0: Turing; 1: deepbrain; 2: Xiaomi)
    private String license;//Unique device identifier

    //Alarm info
    private AlarmListInfo alarmListInfo;
    //Alarm info
    private List<DefaultAlarmBell> alarmDefaultBells;
    //Alarm data structure version
    private int alarmVersion;

    //Alarm extension-field support flag
    private byte alarmExpandFlag = 0x00;

    //Music name
    private MusicNameInfo musicNameInfo;
    //Music state
    private MusicStatusInfo musicStatusInfo;
    //Aux playback state
    private boolean isAuxPlay;

    //Playable formats
    private String playFileFormat;

    //Other info
    private boolean emitterSupport;//Whether peripheral mode is supported
    private int emitterMode;//0x00: normal mode  0x01: peripheral mode
    private int cluster;//Cluster number of the file currently playing
    private byte currentDevIndex;//Device index of the file currently playing

    private boolean supportVolumeSync;//Whether volume sync is supported
    private boolean supportSearchDev; //Whether device search is supported
    private boolean supportSoundCard; //Whether sound-card function is supported
    private boolean supportExtFlashTransfer; //Whether external Flash transfer is supported
    private boolean supportAnc; //Whether active noise cancellation (ANC) is supported

    private EqPresetInfo eqPresetInfo;
    private EqInfo eqInfo;
    private LightControlInfo lightControlInfo;


    private EqInfo soundCardEqInfo;

    private boolean supportOfflineShow = false;//Whether to show the feature icon when USB, SD or line-in is offline

    private boolean banEq = false;//Prevent the app from adjusting the device EQ
    private boolean fatFsException = false; //Whether the FatFs file system is faulty

    private VoiceMode currentVoiceMode; //Current noise-processing mode info
    private List<VoiceMode> voiceModeList; //All noise-processing mode info


    public static DeviceInfo convertFromTargetInfo(TargetInfoResponse targetInfo) {
        if (targetInfo == null) return null;
        return new DeviceInfo().setPid(targetInfo.getPid()).setVid(targetInfo.getVid())
                .setVolume(targetInfo.getVolume()).setMaxVol(targetInfo.getMaxVol())
                .setQuantity(targetInfo.getQuantity()).setFunctionMask(targetInfo.getFunctionMask())
                .setCurFunction(targetInfo.getCurFunction()).setHideRadio(targetInfo.isHideNetRadio())
                .setSdkType(targetInfo.getSdkType())
                .setVersionCode(targetInfo.getVersionCode()).setVersionName(targetInfo.getVersionName())
                .setProtocolVersion(targetInfo.getProtocolVersion()).setCustomVersionMsg(targetInfo.getCustomVersionMsg())
                .setAuthKey(targetInfo.getAuthKey()).setProjectCode(targetInfo.getProjectCode())
                .setPlatform(targetInfo.getPlatform()).setLicense(targetInfo.getLicense())
                .setEmitterSupport(targetInfo.isEmitterSupport()).setEmitterMode(targetInfo.getEmitterStatus())
                .setUid(targetInfo.getVid()).setEdrAddr(targetInfo.getEdrAddr())
                .setSupportOfflineShow(targetInfo.isSupportOfflineShow())
                .setSupportVolumeSync(targetInfo.isSupportVolumeSync())
                .setSupportSoundCard(targetInfo.isSupportSoundCard())
                .setSupportSearchDev(targetInfo.isSupportSearchDevice())
                .setBanEq(targetInfo.isBanEq())
                .setSupportSearchDev(targetInfo.isSupportSearchDevice())
                .setSupportExtFlashTransfer(targetInfo.isSupportExternalFlashTransfer())
                .setSupportAnc(targetInfo.isSupportAnc());

    }

    public int getPid() {
        return pid;
    }

    public DeviceInfo setPid(int pid) {
        this.pid = pid;
        return this;
    }

    public int getVid() {
        return vid;
    }

    public DeviceInfo setVid(int vid) {
        this.vid = vid;
        return this;
    }

    public int getVolume() {
        return volume;
    }

    public DeviceInfo setVolume(int volume) {
        this.volume = volume;
        return this;
    }

    public int getMaxVol() {
        return maxVol;
    }

    public DeviceInfo setMaxVol(int maxVol) {
        this.maxVol = maxVol;
        return this;
    }

    public int getQuantity() {
        return quantity;
    }

    public DeviceInfo setQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public int getFunctionMask() {
        return functionMask;
    }

    public DeviceInfo setFunctionMask(int functionMask) {
        this.functionMask = functionMask;
        return this;
    }

    public byte getCurFunction() {
        return curFunction;
    }

    public DeviceInfo setCurFunction(byte curFunction) {
        this.curFunction = curFunction;
        return this;
    }

    public boolean isHideRadio() {
        return hideNetRadio;
    }

    public DeviceInfo setHideRadio(boolean hideNetRadio) {
        this.hideNetRadio = hideNetRadio;
        return this;
    }

    public int getSdkType() {
        return sdkType;
    }

    public DeviceInfo setSdkType(int sdkType) {
        this.sdkType = sdkType;
        return this;
    }

    public int getVersionCode() {
        return versionCode;
    }

    public DeviceInfo setVersionCode(int versionCode) {
        this.versionCode = versionCode;
        return this;
    }

    public String getVersionName() {
        return versionName;
    }

    public DeviceInfo setVersionName(String versionName) {
        this.versionName = versionName;
        return this;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public DeviceInfo setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
        return this;
    }

    public String getCustomVersionMsg() {
        return customVersionMsg;
    }

    public DeviceInfo setCustomVersionMsg(String customVersionMsg) {
        this.customVersionMsg = customVersionMsg;
        return this;
    }

    public String getAuthKey() {
        return authKey;
    }

    public DeviceInfo setAuthKey(String authKey) {
        this.authKey = authKey;
        return this;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public DeviceInfo setProjectCode(String projectCode) {
        this.projectCode = projectCode;
        return this;
    }

    public int getPlatform() {
        return platform;
    }

    public DeviceInfo setPlatform(int platform) {
        this.platform = platform;
        return this;
    }

    public String getLicense() {
        return license;
    }

    public DeviceInfo setLicense(String license) {
        this.license = license;
        return this;
    }

    public AlarmListInfo getAlarmListInfo() {
        return alarmListInfo;
    }

    public DeviceInfo setAlarmListInfo(AlarmListInfo alarmListInfo) {
        this.alarmListInfo = alarmListInfo;
        return this;
    }

    public String getPlayFileFormat() {
        return playFileFormat;
    }

    public DeviceInfo setPlayFileFormat(String playFileFormat) {
        this.playFileFormat = playFileFormat;
        return this;
    }

    public boolean isEmitterSupport() {
        return emitterSupport;
    }

    public DeviceInfo setEmitterSupport(boolean emitterSupport) {
        this.emitterSupport = emitterSupport;
        return this;
    }

    public int getEmitterMode() {
        return emitterMode;
    }

    public DeviceInfo setEmitterMode(int emitterMode) {
        this.emitterMode = emitterMode;
        return this;
    }

    public MusicNameInfo getMusicNameInfo() {
        return musicNameInfo;
    }

    public DeviceInfo setMusicNameInfo(MusicNameInfo musicNameInfo) {
        this.musicNameInfo = musicNameInfo;
        if (musicNameInfo != null) {
            this.cluster = musicNameInfo.getCluster();
        }
        return this;
    }

    public MusicStatusInfo getMusicStatusInfo() {
        return musicStatusInfo;
    }

    public DeviceInfo setMusicStatusInfo(MusicStatusInfo musicStatusInfo) {
        this.musicStatusInfo = musicStatusInfo;
        if (musicStatusInfo != null) {
            this.currentDevIndex = (byte) musicStatusInfo.getCurrentDev();
        }
        return this;
    }

    public boolean isAuxPlay() {
        return isAuxPlay;
    }

    public DeviceInfo setAuxPlay(boolean auxPlay) {
        isAuxPlay = auxPlay;
        return this;
    }

    public int getUid() {
        return uid;
    }

    public DeviceInfo setUid(int uid) {
        this.uid = uid;
        return this;
    }

    public String getEdrAddr() {
        return edrAddr;
    }

    public DeviceInfo setEdrAddr(String edrAddr) {
        this.edrAddr = edrAddr;
        return this;
    }


    public boolean isBtEnable() {
        return functionMask == 0 || checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_BT);
    }

    public boolean isDevMusicEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_MUSIC);
    }

    public boolean isRTCEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_RTC);
    }

    public boolean isAuxEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_AUX);
    }

    public boolean isFmEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_FM);
    }

    public boolean isLightEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_LIGHT);
    }

    public boolean isFmTxEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_FMTX);
    }

    public boolean isEQEnable() {
        return true; //checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_EQ);
    }

    public boolean isSPDIFEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_SPDIF);
    }

    public boolean isPCSlaveEnable() {
        return checkDevModeExist(AttrAndFunCode.SYS_INFO_FUNCTION_PC_SLAVE);
    }

    public DeviceInfo setCluster(int cluster) {
        this.cluster = cluster;
        return this;
    }

    public int getCluster() {
        return cluster;
    }

    public DeviceInfo setCurrentDevIndex(byte currentDevIndex) {
        this.currentDevIndex = currentDevIndex;
        return this;
    }

    public byte getCurrentDevIndex() {
        return currentDevIndex;
    }

    /**
     * Check whether the device mode exists
     *
     * @param mode device mode
     *             <p>See the FUNCTION field of {@link AttrAndFunCode} for details,
     *             excluding {@link AttrAndFunCode#SYS_INFO_FUNCTION_PUBLIC}</p>
     * @return result
     */
    public boolean checkDevModeExist(byte mode) {
        if (mode > 32) return false;
        byte value = CHexConver.intToByte((int) Math.pow(2, CHexConver.byteToInt(mode)));
        return (functionMask & value) == value;
    }

    public DeviceInfo setEqInfo(EqInfo eqInfo) {
        this.eqInfo = eqInfo;
        return this;
    }

    public EqInfo getEqInfo() {
        return eqInfo;
    }

    public LightControlInfo getLightControlInfo() {
        return lightControlInfo;
    }

    public DeviceInfo setLightControlInfo(LightControlInfo lightControlInfo) {
        this.lightControlInfo = lightControlInfo;
        return this;
    }

    public DeviceInfo setEqPresetInfo(EqPresetInfo eqPresetInfo) {
        this.eqPresetInfo = eqPresetInfo;
        return this;
    }

    public EqPresetInfo getEqPresetInfo() {
        return eqPresetInfo;
    }


    public boolean isSupportOfflineShow() {
        return supportOfflineShow;
    }

    public DeviceInfo setSupportOfflineShow(boolean supportOfflineShow) {
        this.supportOfflineShow = supportOfflineShow;
        return this;
    }

    public DeviceInfo setSupportVolumeSync(boolean supportVolumeSync) {
        this.supportVolumeSync = supportVolumeSync;
        return this;
    }

    public boolean isSupportVolumeSync() {
        return supportVolumeSync;
    }

    public boolean isSupportSearchDev() {
        return supportSearchDev;
    }

    public DeviceInfo setSupportSearchDev(boolean supportSearchDev) {
        this.supportSearchDev = supportSearchDev;
        return this;
    }

    public DeviceInfo setAlarmDefaultBells(List<DefaultAlarmBell> alarmDefaultBells) {
        this.alarmDefaultBells = alarmDefaultBells;
        return this;
    }

    public List<DefaultAlarmBell> getAlarmDefaultBells() {
        return alarmDefaultBells;
    }

    public DeviceInfo setAlarmVersion(int alarmVersion) {
        this.alarmVersion = alarmVersion;
        return this;
    }

    public int getAlarmVersion() {
        return alarmVersion;
    }

    public DeviceInfo setSupportSoundCard(boolean supportSoundCard) {
        this.supportSoundCard = supportSoundCard;
        return this;
    }


    public boolean isSupportSoundCard() {
        return supportSoundCard;
    }


    public DeviceInfo setSoundCardEqInfo(EqInfo micEqInfo) {
        this.soundCardEqInfo = micEqInfo;
        return this;
    }

    public EqInfo getSoundCardEqInfo() {
        return soundCardEqInfo;
    }

    public DeviceInfo setBanEq(boolean banEq) {
        this.banEq = banEq;
        return this;
    }

    public boolean isBanEq() {
        return banEq;
    }

    public boolean isSupportExtFlashTransfer() {
        return supportExtFlashTransfer;
    }

    public DeviceInfo setSupportExtFlashTransfer(boolean supportExtFlashTransfer) {
        this.supportExtFlashTransfer = supportExtFlashTransfer;
        return this;
    }

    public boolean isFatFsException() {
        return fatFsException;
    }

    public DeviceInfo setFatFsException(boolean fatFsException) {
        this.fatFsException = fatFsException;
        return this;
    }

    public boolean isSupportAnc() {
        return supportAnc;
    }

    public DeviceInfo setSupportAnc(boolean supportAnc) {
        this.supportAnc = supportAnc;
        return this;
    }

    public VoiceMode getCurrentVoiceMode() {
        return currentVoiceMode;
    }

    public DeviceInfo setCurrentVoiceMode(VoiceMode currentVoiceMode) {
        this.currentVoiceMode = currentVoiceMode;
        return this;
    }

    public List<VoiceMode> getVoiceModeList() {
        return voiceModeList;
    }

    public DeviceInfo setVoiceModeList(List<VoiceMode> voiceModeList) {
        this.voiceModeList = voiceModeList;
        return this;
    }

    public DeviceInfo setAlarmExpandFlag(byte alarmExpandFlag) {
        this.alarmExpandFlag = alarmExpandFlag;
        return this;
    }

    public byte getAlarmExpandFlag() {
        return alarmExpandFlag;
    }

    @Override
    public String toString() {
        return "DeviceInfo{" +
                "pid=" + pid +
                ", vid=" + vid +
                ", uid=" + uid +
                ", volume=" + volume +
                ", maxVol=" + maxVol +
                ", quantity=" + quantity +
                ", functionMask=" + functionMask +
                ", curFunction=" + curFunction +
                ", sdkType=" + sdkType +
                ", edrAddr='" + edrAddr + '\'' +
                ", versionCode=" + versionCode +
                ", versionName='" + versionName + '\'' +
                ", protocolVersion='" + protocolVersion + '\'' +
                ", customVersionMsg='" + customVersionMsg + '\'' +
                ", authKey='" + authKey + '\'' +
                ", projectCode='" + projectCode + '\'' +
                ", platform=" + platform +
                ", license='" + license + '\'' +
                ", alarmListInfo=" + alarmListInfo +
                ", musicNameInfo=" + musicNameInfo +
                ", musicStatusInfo=" + musicStatusInfo +
                ", isAuxPlay=" + isAuxPlay +
                ", playFileFormat='" + playFileFormat + '\'' +
                ", emitterSupport=" + emitterSupport +
                ", emitterMode=" + emitterMode +
                ", cluster=" + cluster +
                ", currentDevIndex=" + currentDevIndex +
                ", supportVolumeSync=" + supportVolumeSync +
                ", supportSearchDev=" + supportSearchDev +
                ", eqPresetInfo=" + eqPresetInfo +
                ", eqInfo=" + eqInfo +
                ", supportOfflineShow=" + supportOfflineShow +
                ", alarmVersion=" + alarmVersion +
                ", supportSoundCard=" + supportSoundCard +
                ", supportExtFlashTransfer=" + supportExtFlashTransfer +
                ", fatFsException=" + fatFsException +
                ", isSupportAnc=" + supportAnc +
                ", currentVoiceMode=" + currentVoiceMode +
                ", voiceModeList=" + voiceModeList +
                ", alarmExpandFlag=" + alarmExpandFlag +
                '}';
    }
}
