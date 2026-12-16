package com.jieli.btsmart.demo.auracast;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.bean.auracast.AuracastBroadcast;
import com.jieli.bluetooth.bean.auracast.AuracastRecord;
import com.jieli.bluetooth.bean.auracast.ScanOption;
import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.auracast.AuracastAssistant;
import com.jieli.bluetooth.impl.rcsp.auracast.AuracastRecordHelper;
import com.jieli.bluetooth.interfaces.rcsp.auracast.receiver.AuracastReceiverCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.btsmart.MainApplication;

import java.util.List;

/**
 * AuracastReceiverDemo
 *
 * @author zhongzhuocheng
 * email: zhongzhuocheng@zh-jieli.com
 * create: 2025/12/22
 * note: Auracast receiver feature demo
 */
public class AuracastReceiverDemo {


    private AuracastAssistant auracastAssistant;

    public void init() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        //context
        Context context = MainApplication.getApplication();
        //Initialize the AuracastAssistant object
        auracastAssistant = new AuracastAssistant(context, controller.getRcspOp(), usingDevice);
        //Whether the device supports Auracast
        auracastAssistant.isSupportAuracast();
    }


    public void destroy() {
        if (null == auracastAssistant) return;
        //Destroy the object
        auracastAssistant.destroy();
    }

    public boolean isSupportAuracastReceiver() {
        return null != auracastAssistant && auracastAssistant.isSupportAuracastReceiver();
    }

    public void getListeningSource() {
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        auracastAssistant.requestListeningSource(new OnRcspActionCallback<AuracastBroadcast>() {
            @Override
            public void onSuccess(BluetoothDevice device, AuracastBroadcast message) {
                //Callback: operation succeeded
                //message --- the Auracast broadcast info being operated on. null means none exists
                //The broadcast state is delivered via the AuracastReceiverCallback#onBroadcastState callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
            }
        });
    }

    public boolean isScanningAuracastBroadcast() {
        return null != auracastAssistant && auracastAssistant.isScanning();
    }

    public void checkScanAuracastStatus() {
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        //Run the query search-broadcast-state feature
        auracastAssistant.checkScanStatus(new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                // message --- search state
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
            }
        });
    }

    public void startScanAuracastBroadcast() {
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        if (isScanningAuracastBroadcast()) return; //Searching
        final AuracastReceiverCallback receiverCallback = new AuracastReceiverCallback() {
            @Override
            public void onSearchStarted(int reason) {
                //Callback: search started
                //reason --- reason
                //  - Constants.REASON_BY_SDK       --- triggered by the SDK
                //  - Constants.REASON_BY_DEVICE    --- triggered by the device
            }

            @Override
            public void onSearchStopped(int reason) {
                //Callback: search ended
                //reason --- reason
                //  - Constants.REASON_BY_SDK       --- triggered by the SDK
                //  - Constants.REASON_BY_DEVICE    --- triggered by the device

                //Get all discovered broadcasts
                List<AuracastBroadcast> broadcasts = auracastAssistant.getDiscoveredBroadcast();
                //Remove the receiver event listener
                auracastAssistant.removeAuracastReceiverCallback(this);
            }

            @Override
            public void onBroadcastFound(@NonNull AuracastBroadcast broadcast) {
                //Callback: discovered Auracast broadcast info
            }
        };
        //Register the receiver event listener
        auracastAssistant.addAuracastReceiverCallback(receiverCallback);
        //Search configuration info
        //timeout -- timeout in milliseconds; default is 48 seconds
        //isFilterBroadcast -- whether to filter duplicate broadcast info; default is true
        ScanOption option = new ScanOption();
        //Run the Auracast broadcast search and wait for the result callback
        auracastAssistant.startScan(option, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Callback: operation succeeded
                // message --- operation result
                // - ScanResponse.RESULT_SUCCESS --- operation succeeded / not in search state
                // - ScanResponse.RESULT_SCANNING --- already searching; do not repeat the operation
                // - ScanResponse#RESULT_LISTENING_BROADCAST_BAN_SCAN --- scanning is not allowed while listening to a broadcast
                // - ScanResponse#RESULT_DEVICE_BUSY --- device busy
                //The search state and discovered device results are returned via AuracastReceiverCallback#onSearchStarted,
                // AuracastReceiverCallback#onBroadcastFound and AuracastReceiverCallback#onSearchStopped
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
                auracastAssistant.removeAuracastReceiverCallback(receiverCallback);
            }
        });
    }

    public void stopScanAuracastBroadcast() {
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        if (!isScanningAuracastBroadcast()) return; //Not in search state
        final AuracastReceiverCallback receiverCallback = new AuracastReceiverCallback() {
            @Override
            public void onSearchStopped(int reason) {
                //Callback: search ended
                //reason --- reason
                //  - Constants.REASON_BY_SDK       --- triggered by the SDK
                //  - Constants.REASON_BY_DEVICE    --- triggered by the device
                auracastAssistant.removeAuracastReceiverCallback(this);
            }
        };
        //Register the receiver event listener
        auracastAssistant.addAuracastReceiverCallback(receiverCallback);
        //Run the stop-Auracast-broadcast-search feature
        auracastAssistant.stopScan(new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The search state is returned via AuracastReceiverCallback#onSearchStopped
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
                auracastAssistant.removeAuracastReceiverCallback(receiverCallback);
            }
        });
    }

    public AuracastBroadcast getListeningBroadcast() {
        if (null == auracastAssistant) return null;
        //Get the info of the broadcast being listened to
        return auracastAssistant.getListeningBroadcast();
    }

    public void addSource() {
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        stopScanAuracastBroadcast(); //It is recommended to stop the broadcast search first
        final AuracastBroadcast addBroadcast = new AuracastBroadcast(); //Selected broadcast info
        if (addBroadcast.isEncrypted()) { //If the broadcast is encrypted, the broadcast key must be added
            addBroadcast.setBroadcastCode(new byte[16]);
        }
        final AuracastReceiverCallback receiverCallback = new AuracastReceiverCallback() {
            @Override
            public void onBroadcastState(@NonNull BluetoothDevice device, @NonNull AuracastBroadcast broadcast) {
                //Callback: broadcast state changed
                if (addBroadcast.equals(broadcast)) {
                    if (broadcast.getSyncState() != StateCode.STATE_SYNCING) {
                        auracastAssistant.removeAuracastReceiverCallback(this);
                    }
                }
            }
        };
        //Register the receiver event listener
        auracastAssistant.addAuracastReceiverCallback(receiverCallback);
        //Run the add-audio-source feature
        auracastAssistant.addSource(addBroadcast, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //Audio broadcast sync state; delivered via the AuracastReceiverCallback#onBroadcastState callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
                auracastAssistant.removeAuracastReceiverCallback(receiverCallback);
            }
        });
    }

    public void removeSource() {
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        final AuracastBroadcast broadcast = getListeningBroadcast(); //Get the info of the broadcast being listened to
        if (null == broadcast) return; //Not in music listening state
        final AuracastReceiverCallback receiverCallback = new AuracastReceiverCallback() {
            @Override
            public void onBroadcastState(@NonNull BluetoothDevice device, @NonNull AuracastBroadcast broadcast) {
                //Callback: broadcast state changed
                if (broadcast.getSyncState() != StateCode.STATE_SYNCING) {
                    auracastAssistant.removeAuracastReceiverCallback(this);
                }
            }
        };
        //Register the receiver event listener
        auracastAssistant.addAuracastReceiverCallback(receiverCallback);
        //Run the remove-audio-source feature
        auracastAssistant.removeSource(new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //Audio broadcast sync state; delivered via the AuracastReceiverCallback#onBroadcastState callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
                auracastAssistant.removeAuracastReceiverCallback(receiverCallback);
            }
        });
    }

    public void observerRecordChange(){
        if (!isSupportAuracastReceiver()) return; //Auracast receiver feature not supported
        final  AuracastReceiverCallback receiverCallback = new AuracastReceiverCallback() {
            @Override
            public void onRecordChange(int op, AuracastRecord record) {
                //Callback: record changed
                //op --- operation code
                //   - AuracastRecordHelper.OP_ADD --- add operation
                //   - AuracastRecordHelper.OP_MODIFY --- modify operation
                //   - AuracastRecordHelper.OP_DELETE --- delete operation
                //   - AuracastRecordHelper.OP_CLEAR --- clear operation
                //record --- history record
            }
        };
        //Register the receiver event listener
        auracastAssistant.addAuracastReceiverCallback(receiverCallback);
        //When listening is no longer needed, remember to remove the listener
        //        auracastAssistant.removeAuracastRecords(receiverCallback);
    }

    public void getAuracastRecords() {
        if (null == auracastAssistant) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        //Get Auracast broadcast history
        List<AuracastRecord> records = auracastAssistant.getAuracastRecords(usingDevice.getAddress());
    }

    public void findAuracastRecord(AuracastBroadcast broadcast) {
        if (null == auracastAssistant) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        //Find the corresponding Auracast broadcast history record
        AuracastRecord record = auracastAssistant.findAuracastRecord(usingDevice.getAddress(), broadcast);
    }


    public void removeAuracastRecord(AuracastRecord record) {
        if (null == auracastAssistant) return;
        //Remove the corresponding Auracast broadcast history record
        auracastAssistant.removeAuracastRecord(record);
    }

    public void removeAuracastRecords() {
        if (null == auracastAssistant) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        //Remove all Auracast broadcast records for the device
        auracastAssistant.removeAuracastRecords(usingDevice.getAddress());
    }
}
