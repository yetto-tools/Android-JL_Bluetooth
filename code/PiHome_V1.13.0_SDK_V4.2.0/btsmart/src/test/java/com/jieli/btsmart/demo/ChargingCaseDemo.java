package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.charging_case.ChargingCaseInfo;
import com.jieli.bluetooth.bean.command.health.message.Weather;
import com.jieli.bluetooth.bean.message.MessageInfo;
import com.jieli.bluetooth.bean.settings.v0.BoundDeviceState;
import com.jieli.bluetooth.bean.settings.v0.ResourceInfo;
import com.jieli.bluetooth.bean.settings.v0.SDKMessage;
import com.jieli.bluetooth.bean.settings.v0.ScreenInfo;
import com.jieli.bluetooth.bean.settings.v0.SettingFunction;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.charging_case.ChargingCaseOpImpl;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.interfaces.rcsp.charging_case.OnChargingCaseListener;
import com.jieli.filebrowse.bean.RegFile;
import com.jieli.filebrowse.bean.SDCardBean;

import org.junit.Test;

import java.util.List;

/**
 * ChargingCaseDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Color-screen charging case feature example code
 * @since 2024/6/21
 */
public class ChargingCaseDemo {

    @Test
    public void observeChargingCaseCallback() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Add the color-screen charging case event listener
        final OnChargingCaseListener listener = new OnChargingCaseListener() {

            @Override
            public void onInit(BluetoothDevice device, int state) {
                //Callback: initialization state
                //0 --- success
                //Other values are error codes; see the [Error codes] section
            }

            @Override
            public void onChargingCaseInfoChange(BluetoothDevice device, @ChargingCaseInfo.Function int func, ChargingCaseInfo info) {
                //Callback: color-screen charging case feature changed
                switch (func) {
                    case ChargingCaseInfo.FUNC_BRIGHTNESS:
                        info.getBrightness();
                        break;
                    case ChargingCaseInfo.FUNC_FLASHLIGHT:
                        info.isFlashlightOn();
                        break;
                    case ChargingCaseInfo.FUNC_SCREEN_SAVERS:
                        info.getScreenSavers();
                        break;
                    case ChargingCaseInfo.FUNC_CURRENT_SCREEN_SAVER:
                        info.getCurrentScreenSaver();
                        break;
                    case ChargingCaseInfo.FUNC_CURRENT_BOOT_ANIM:
                        info.getCurrentBootAnim();
                        break;
                    case ChargingCaseInfo.FUNC_WALLPAPERS:
                        info.getWallpapers();
                        break;
                    case ChargingCaseInfo.FUNC_CURRENT_WALLPAPER:
                        info.getCurrentWallpaper();
                        break;
                }
            }

            @Override
            public void onChargingCaseEvent(BluetoothDevice device, SettingFunction function) {
                //Callback: color-screen charging case feature event; it is also delivered via the onChargingCaseInfoChange interface, so it can be ignored
            }
        };
        chargingCaseOp.addOnChargingCaseListener(listener);
        //Step3. When listening is no longer needed, remember to release the listener
        //chargingCaseOp.removeListener(listener);
    }

    public void getChargingCaseInfo(){
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Get cached color-screen charging case info
        chargingCaseOp.getChargingCaseInfo(RCSPController.getInstance().getUsingDevice());
    }

    @Test
    public void getBoundDeviceState() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get paired device info
        chargingCaseOp.getBoundDeviceState(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<BoundDeviceState>() {
            @Override
            public void onSuccess(BluetoothDevice device, BoundDeviceState message) {
                //Callback: operation succeeded and result
                //message -- paired device info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void readScreenInfo() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get device screen info
        chargingCaseOp.readScreenInfo(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<ScreenInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, ScreenInfo message) {
                //Callback: operation succeeded and result
                //message -- screen info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }


    public void readSDKMessage(){
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get device screen info
        chargingCaseOp.readSDKMessage(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<SDKMessage>() {
            @Override
            public void onSuccess(BluetoothDevice device, SDKMessage message) {
                //Callback: operation succeeded and result
                //message -- SDK info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
                //error.getSubCode() --- error code
                //error.getMessage() --- error description
            }
        });
    }

    @Test
    public void getBrightness() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get screen brightness
        chargingCaseOp.getBrightness(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Callback: operation succeeded and result
                //message -- brightness, range: 0 - 100%
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void setBrightness() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to set screen brightness
        //brightness -- brightness, range: 0 - 100%
        int brightness = 60;
        chargingCaseOp.setBrightness(RCSPController.getInstance().getUsingDevice(), brightness, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void getFlashlightState() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get flashlight state
        chargingCaseOp.getFlashlightState(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void setFlashlightState() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to set the flashlight
        //isOn -- on/off
        boolean isOn = true;
        chargingCaseOp.setFlashlightState(RCSPController.getInstance().getUsingDevice(), isOn, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    public void browseScreenSavers() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Select the storage to browse
        final BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        List<SDCardBean> onlineStorages = chargingCaseOp.getOnlineStorages(device); //Get the list of online storage devices
        if (onlineStorages.isEmpty()) return; //No storage device. Operation failed.
        SDCardBean target = null;
        for (SDCardBean storage : onlineStorages) {
            //Look for Flash and Flash2 first
            if (storage.getIndex() == SDCardBean.INDEX_FLASH || storage.getIndex() == SDCardBean.INDEX_FLASH2) {
                target = storage;
                break;
            }
        }
        if (target == null) {
            target = onlineStorages.get(0);
        }
        //Step3. Call the interface to browse screensavers
        //Get the storage handle
        int devHandler = target.getDevHandler();
        chargingCaseOp.browseScreenSavers(device, devHandler, new OnRcspActionCallback<List<RegFile>>() {
            @Override
            public void onSuccess(BluetoothDevice device, List<RegFile> message) {
                //Callback: operation succeeded
                //message --- resource list
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
                //error.getSubCode() --- error code
                //error.getMessage() --- error description
            }
        });
    }

    @Test
    public void getCurrentScreenSaver() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get current screensaver info
        chargingCaseOp.getCurrentScreenSaver(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<ResourceInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, ResourceInfo message) {
                //Callback: operation succeeded and result
                //message -- resource info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void setCurrentScreenSaver() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Select the storage to browse
        final BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        List<SDCardBean> onlineStorages = chargingCaseOp.getOnlineStorages(device); //Get the list of online storage devices
        if (onlineStorages.isEmpty()) return; //No storage device. Operation failed.
        SDCardBean target = null;
        for (SDCardBean storage : onlineStorages) {
            //Look for Flash and Flash2 first
            if (storage.getIndex() == SDCardBean.INDEX_FLASH || storage.getIndex() == SDCardBean.INDEX_FLASH2) {
                target = storage;
                break;
            }
        }
        if (target == null) {
            target = onlineStorages.get(0);
        }
        //Step3. Call the interface to set the current screensaver
        int devHandle = target.getDevHandler(); //Storage handle
        String filePath = "Screensaver path on device";
        chargingCaseOp.setCurrentScreenSaver(RCSPController.getInstance().getUsingDevice(), devHandle, filePath, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void getCurrentBootAnim() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get current boot animation info
        chargingCaseOp.getCurrentBootAnim(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<ResourceInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, ResourceInfo message) {
                //Callback: operation succeeded and result
                //message -- resource info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void setCurrentBootAnim() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Select the storage to browse
        final BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        List<SDCardBean> onlineStorages = chargingCaseOp.getOnlineStorages(device); //Get the list of online storage devices
        if (onlineStorages.isEmpty()) return; //No storage device. Operation failed.
        SDCardBean target = null;
        for (SDCardBean storage : onlineStorages) {
            //Look for Flash and Flash2 first
            if (storage.getIndex() == SDCardBean.INDEX_FLASH || storage.getIndex() == SDCardBean.INDEX_FLASH2) {
                target = storage;
                break;
            }
        }
        if (target == null) {
            target = onlineStorages.get(0);
        }
        //Step3. Call the interface to set the current boot animation
        int devHandle = target.getDevHandler(); //Storage handle
        String filePath = "Boot animation path on device";
        chargingCaseOp.setCurrentBootAnim(RCSPController.getInstance().getUsingDevice(), devHandle, filePath, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    @Test
    public void syncWeatherInfo() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the weather sync interface
        //weather -- weather info
        Weather weather = new Weather(new byte[0]);
        chargingCaseOp.syncWeatherInfo(RCSPController.getInstance().getUsingDevice(), weather, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }


    public void pushMessage() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the push message interface
        //messageInfo -- message info
        MessageInfo messageInfo = new MessageInfo();
        chargingCaseOp.pushMessageInfo(RCSPController.getInstance().getUsingDevice(), messageInfo, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    public void removeMessage() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the delete message interface
        //messageInfo -- message info
        //When deleting a message, the key is the [package name] + [timestamp]
        MessageInfo messageInfo = new MessageInfo();
        chargingCaseOp.removeMessageInfo(RCSPController.getInstance().getUsingDevice(), messageInfo, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    public void browseWallPapers(){
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Select the storage to browse
        final BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        List<SDCardBean> onlineStorages = chargingCaseOp.getOnlineStorages(device); //Get the list of online storage devices
        if (onlineStorages.isEmpty()) return; //No storage device. Operation failed.
        SDCardBean target = null;
        for (SDCardBean storage : onlineStorages) {
            //Look for Flash and Flash2 first
            if (storage.getIndex() == SDCardBean.INDEX_FLASH || storage.getIndex() == SDCardBean.INDEX_FLASH2) {
                target = storage;
                break;
            }
        }
        if (target == null) {
            target = onlineStorages.get(0);
        }
        //Step3. Call the interface to browse wallpaper resources
        //Get the storage handle
        int devHandler = target.getDevHandler();
        chargingCaseOp.browseWallPapers(device, devHandler, new OnRcspActionCallback<List<RegFile>>() {
            @Override
            public void onSuccess(BluetoothDevice device, List<RegFile> message) {
                //Callback: operation succeeded
                //message --- resource list
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
                //error.getSubCode() --- error code
                //error.getMessage() --- error description
            }
        });
    }


    public void getCurrentWallPaper() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to get current screensaver info
        chargingCaseOp.getCurrentWallPaper(RCSPController.getInstance().getUsingDevice(), new OnRcspActionCallback<ResourceInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, ResourceInfo message) {
                //Callback: operation succeeded and result
                //message -- resource info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }

    public void setCurrentWallPaper() {
        //Step1. Create the color-screen charging case implementation class
        ChargingCaseOpImpl chargingCaseOp = ChargingCaseOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Select the storage to browse
        final BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        List<SDCardBean> onlineStorages = chargingCaseOp.getOnlineStorages(device); //Get the list of online storage devices
        if (onlineStorages.isEmpty()) return; //No storage device. Operation failed.
        SDCardBean target = null;
        for (SDCardBean storage : onlineStorages) {
            //Look for Flash and Flash2 first
            if (storage.getIndex() == SDCardBean.INDEX_FLASH || storage.getIndex() == SDCardBean.INDEX_FLASH2) {
                target = storage;
                break;
            }
        }
        if (target == null) {
            target = onlineStorages.get(0);
        }
        //Step3. Call the interface to set the current screensaver
        //Get the storage handle
        int devHandler = target.getDevHandler();
        String filePath = "Screensaver path on device";
        chargingCaseOp.setCurrentScreenSaver(RCSPController.getInstance().getUsingDevice(), devHandler, filePath, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }
}
