package com.jieli.btsmart.ui.widget.product_dialog;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.text.TextUtils;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.constant.JL_DeviceType;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.tool.product.DefaultResFactory;
import com.jieli.btsmart.util.AppUtil;
import com.jieli.btsmart.util.ProductUtil;
import com.jieli.component.utils.FileUtil;
import com.jieli.component.utils.SystemUtil;
import com.jieli.jl_http.JL_HttpClient;
import com.jieli.jl_http.bean.ProductDesignMessage;
import com.jieli.jl_http.bean.ProductModel;
import com.jieli.jl_http.interfaces.IActionListener;
import com.jieli.jl_http.interfaces.IDownloadListener;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Advertising packet info handling
 *
 * @author zqjasonZhong
 * @date 2019/8/6
 */
public class BleScanMessageHandler {
    private final static String TAG = "BleScanMessageHandler";
    private volatile static BleScanMessageHandler instance;
    private Context mContext;
    private Set<String> hashTaskList;
    private final Set<String> interceptor = new HashSet<>();

    public interface OnServiceUpdateCallback {

        void onUpdate(ProductDesign design);

        void onError(int code, String message);
    }

    private BleScanMessageHandler(Context context) {
        mContext = SystemUtil.checkNotNull(context);
    }

    public static BleScanMessageHandler getInstance() {
        if (instance == null) {
            synchronized (BleScanMessageHandler.class) {
                if (instance == null) {
                    instance = new BleScanMessageHandler(AppUtil.getContext());
                }
            }
        }
        return instance;
    }

    public void release() {
        if (hashTaskList != null) {
            hashTaskList.clear();
            hashTaskList = null;
        }
        interceptor.clear();
        mContext = null;
        instance = null;
    }

    public List<ProductDesignItem> handlerProductDesign(BleScanMessage scanMessage) {
        if (mContext == null) return null;
        if (scanMessage == null) return null;
        List<ProductDesignItem> itemList = null;
        switch (scanMessage.getDeviceType()) {
            case JL_DeviceType.JL_DEVICE_TYPE_TWS_HEADSET_V1:
            case JL_DeviceType.JL_DEVICE_TYPE_TWS_HEADSET_V2:
                itemList = defaultTwsHeadsetDesign(scanMessage);
                break;
            case JL_DeviceType.JL_DEVICE_TYPE_CHARGING_BIN:
            case JL_DeviceType.JL_DEVICE_TYPE_SOUND_CARD:
            case JL_DeviceType.JL_DEVICE_TYPE_SOUNDBOX:
                itemList = defaultTwsSoundBoxDesign(scanMessage);
                break;
        }

        if (itemList == null || itemList.size() == 0) {
            itemList = defaultTwsHeadsetDesign(scanMessage);
        }
        return itemList;
    }

    public List<ProductDesignItem> handlerConnectedDeviceStatus(BleScanMessage scanMessage, int action) {
        if (mContext == null) return null;
        if (scanMessage == null) return null;
        List<ProductDesignItem> itemList = new ArrayList<>();
        int leftQuantity = scanMessage.getLeftDeviceQuantity();
        int rightQuantity = scanMessage.getRightDeviceQuantity();
        int chargingBinQuantity = scanMessage.getChargingBinQuantity();
//        String deviceType = ProductUtil.getDeviceTypeByADV(mContext, scanMessage);
//        String productType = deviceType == null ? SConstant.DEVICE_HEADSET : deviceType;
//
        String scene;
        boolean isCharging;
        int failedRes;
        ProductDesign left = null;
        ProductDesign right = null;
        ProductDesign chargingBin = null;
        if (leftQuantity > 0) {
            scene = ProductModel.MODEL_DEVICE_LEFT_IDLE.getValue();
            isCharging = scanMessage.isLeftCharging();
            failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getLeftImg();
//                    SConstant.DEVICE_HEADSET.equals(productType) ? R.drawable.ic_headset_left : R.drawable.ic_default_product_design;
            left = fillProductDesign(scanMessage, action, isCharging, leftQuantity, scene, failedRes);
        }
        if (rightQuantity > 0) {
            scene = ProductModel.MODEL_DEVICE_RIGHT_IDLE.getValue();
            isCharging = scanMessage.isRightCharging();
            failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getRightImg();
//                    SConstant.DEVICE_HEADSET.equals(productType) ? R.drawable.ic_headset_right : R.drawable.ic_default_product_design;
            right = fillProductDesign(scanMessage, action, isCharging, rightQuantity, scene, failedRes);
        }
        if (chargingBinQuantity > 0) {
            scene = ProductModel.MODEL_DEVICE_CHARGING_BIN_IDLE.getValue();
            isCharging = scanMessage.isDeviceCharging();
            failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getBinImg();
            //R.drawable.ic_charging_bin;
            chargingBin = fillProductDesign(scanMessage, action, isCharging, chargingBinQuantity, scene, failedRes);
        }
        /*
         * Left earbud present (the left earbud is the primary by default)
         * Battery level 0: treat the device as not present
         * Battery level above 0: treat the device as present
         */
        if (leftQuantity > 0) {
            ProductDesignItem firstItem = new ProductDesignItem();
            ProductDesignItem secondItem = null;

            //First view
            firstItem.setFirstProduct(left);  //Add the first product info to view 1

            if (rightQuantity > 0) { //Right earbud present
                if (chargingBinQuantity > 0) { //Charging case present: both earbuds are in the case
                    firstItem.setSecondProduct(right); //Add the second product info to view 1
                    firstItem.setType(ProductDesignItem.VIEW_TYPE_DOUBLE); //Change to the dual-device layout

                    //Second view
                    secondItem = new ProductDesignItem();
                    secondItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE); //Default is the single-device layout
                    secondItem.setFirstProduct(chargingBin); //Add the charging case product design
                } else { //Charging case not present
                    //Left earbud is not charging and right earbud is not charging, and the device is an earphone type
                    boolean isHeadset = scanMessage.getDeviceType() == JL_DeviceType.JL_DEVICE_TYPE_TWS_HEADSET_V1 || scanMessage.getDeviceType() == JL_DeviceType.JL_DEVICE_TYPE_TWS_HEADSET_V2;
                    if (!scanMessage.isLeftCharging() && !scanMessage.isRightCharging() && isHeadset) {
                        //Reset to the dual-earbud product info
                        scene = ProductModel.MODEL_DOUBLE_HEADSET.getValue();
                        isCharging = false;
                        failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getDoubleImg();
                        int quantity = Math.min(leftQuantity, rightQuantity);//Show the lowest value
                        ProductDesign doubleDesign = fillProductDesign(scanMessage, action, isCharging, quantity, scene, failedRes);
                        firstItem.setFirstProduct(doubleDesign);
                        firstItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE); //Single-device layout
                    } else {
                        firstItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);

                        secondItem = new ProductDesignItem();
                        secondItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);
                        secondItem.setFirstProduct(right);
                    }
                }
            } else {
                if (chargingBinQuantity > 0) { //Charging case present: one earbud is in the case
                    //Second view
                    secondItem = new ProductDesignItem();
                    secondItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE); //Default is the single-device layout
                    secondItem.setFirstProduct(chargingBin); //Add the charging case product design
                }
            }
            itemList.add(firstItem);
            if (secondItem != null) {
                itemList.add(secondItem);
            }
        } else if (rightQuantity > 0) { //Right device online; this considers the speaker case
            ProductDesignItem firstItem = new ProductDesignItem();
            firstItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);
            //First device layout
            firstItem.setFirstProduct(right);  //Default right-earbud product design
            itemList.add(firstItem);

            if (chargingBinQuantity > 0) { //Charging case present: one earbud is in the case
                //Second view
                ProductDesignItem secondItem = new ProductDesignItem();
                secondItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE); //Default is the single-device layout
                secondItem.setFirstProduct(chargingBin); //Add the charging case product design
                itemList.add(secondItem);
            }
        }
        if (itemList.size() == 0) {
            itemList = handlerProductDesign(scanMessage);
        }
        return itemList;
    }

    private ProductDesign fillProductDesign(BleScanMessage scanMessage, int action, boolean isCharging, int quantity, String scene, int failedRes) {
        if (scanMessage == null) return null;
        return fillProductDesign(scanMessage.getVid(), scanMessage.getUid(), scanMessage.getPid(), action, isCharging, quantity, scene, failedRes);
    }

    private ProductDesign fillProductDesign(int vid, int uid, int pid, int action, boolean isCharging, int quantity, String scene, int failedRes) {
        ProductDesign design = new ProductDesign();
        design.setAction(action);
        design.setCharging(isCharging);
        design.setQuantity(quantity);
        //Scene for setting the layout
        design.setScene(scene);
        //Get cached server image
        String fileUrl = ProductUtil.findCacheDesign(mContext, vid, uid, pid, scene);
        if (!TextUtils.isEmpty(fileUrl)) { //Cached image address obtained successfully
            design.setImageUrl(fileUrl);
            design.setGif(ProductUtil.isGifFile(fileUrl));
        }
        //Set the device default image (determine whether it is a speaker or earphone)
        design.setFailedRes(failedRes);
        return design;
    }

    public void requestProductDesignFromService(final BleScanMessage scanMessage, final List<ProductDesignItem> dataList, final OnServiceUpdateCallback callback) {
        if (mContext == null || scanMessage == null) return;
        if (!ProductUtil.getUpdateService(scanMessage.getEdrAddr()) && !isContainsInterceptor(scanMessage.getEdrAddr())) { //Check whether data has already been updated from the server
            JL_Log.i(TAG, "requestProductDesign :: " + scanMessage);
            interceptor.add(scanMessage.getEdrAddr()); //Add the blacklist download
            JL_HttpClient.getInstance().requestProductDesign(scanMessage.getUid(), scanMessage.getPid(), new IActionListener<List<ProductDesignMessage>>() {
                @Override
                public void onSuccess(List<ProductDesignMessage> response) {
                    handleGetProductMessage(response, scanMessage, dataList, callback);
                    interceptor.remove(scanMessage.getEdrAddr());
                }

                @Override
                public void onError(int code, String message) {
                    JL_Log.e(TAG, "requestProductDesign :: error : code = " + code + ",message = " + message);
                    if (callback != null) {
                        callback.onError(code, message);
                    }
                    interceptor.remove(scanMessage.getEdrAddr());
                }
            });
        }
    }

    private void removeTaskList(String edrAddr, String hash) {
        if (hashTaskList != null && !TextUtils.isEmpty(hash)) {
            hashTaskList.remove(hash);
            if (hashTaskList.size() == 0 && !TextUtils.isEmpty(edrAddr)) {
                ProductUtil.updateServiceMap(edrAddr, true);
            }
        }
    }

    private List<ProductDesignItem> defaultTwsHeadsetDesign(BleScanMessage scanMessage) {
        int action = ProductDesign.ACTION_HIDE_QUANTITY;
        List<ProductDesignItem> itemList = new ArrayList<>();
        ProductDesignItem firstItem = new ProductDesignItem();
        ProductDesignItem secondItem = new ProductDesignItem();
        //First device layout
        String scene = ProductModel.MODEL_DOUBLE_HEADSET.getValue();
        boolean isCharging = scanMessage.isLeftCharging() && scanMessage.isRightCharging();
        int failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getDoubleImg();
        int quantity = Math.min(scanMessage.getLeftDeviceQuantity(), scanMessage.getRightDeviceQuantity());
        ProductDesign doubleHeadset = fillProductDesign(scanMessage, action, isCharging, quantity, scene, failedRes);
        firstItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);
        firstItem.setFirstProduct(doubleHeadset);  //Default left-earbud product design

//        ProductDesign second = new ProductDesign();
//        second.setAction(action);
//        second.setCharging(scanMessage.isRightCharging());
//        second.setQuantity(scanMessage.getRightDeviceQuantity());
//        second.setFailedRes(R.drawable.ic_headset_right);
//        second.setScene(ProductModel.MODEL_DEVICE_RIGHT_IDLE.getValue());
//        fileUrl = ProductUtil.findCacheDesign(mContext, scanMessage.getVid(), scanMessage.getUid(), scanMessage.getPid(), second.getScene());
//        if (!TextUtils.isEmpty(fileUrl)) {
//            second.setImageUrl(fileUrl);
//            second.setGif(ProductUtil.isGifFile(fileUrl));
//        } else {
//            second.setImageUrl(null);
//            second.setGif(false);
//        }
//        firstItem.setSecondProduct(second); //Default right-earbud product design
        firstItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);

        //Second device layout
        secondItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);
        scene = ProductModel.MODEL_DEVICE_CHARGING_BIN_IDLE.getValue();
        isCharging = scanMessage.isDeviceCharging();
        failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getBinImg();
        quantity = scanMessage.getChargingBinQuantity();
        ProductDesign chargingBin = fillProductDesign(scanMessage, action, isCharging, quantity, scene, failedRes);
        secondItem.setFirstProduct(chargingBin);  //Default charging case product design

        itemList.add(firstItem);
        itemList.add(secondItem);
        return itemList;
    }

    private List<ProductDesignItem> defaultTwsSoundBoxDesign(BleScanMessage scanMessage) {
        int action = ProductDesign.ACTION_HIDE_QUANTITY;
        List<ProductDesignItem> itemList = new ArrayList<>();
        ProductDesignItem firstItem = new ProductDesignItem();
        ProductDesignItem secondItem = null;
        //First device layout
        String scene = ProductModel.MODEL_DEVICE_LEFT_IDLE.getValue();
        boolean isCharging = scanMessage.isLeftCharging();
        int failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getLeftImg();
        int quantity = scanMessage.getLeftDeviceQuantity();
        ProductDesign left = fillProductDesign(scanMessage, action, isCharging, quantity, scene, failedRes);
        firstItem.setFirstProduct(left);  //Default first speaker product design
        firstItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);

        //Second device layout
        if (scanMessage.getRightDeviceQuantity() > 0) {
            secondItem = new ProductDesignItem();
            secondItem.setType(ProductDesignItem.VIEW_TYPE_SINGLE);
            scene = ProductModel.MODEL_DEVICE_RIGHT_IDLE.getValue();
            isCharging = scanMessage.isRightCharging();
            failedRes = DefaultResFactory.createByDeviceType(scanMessage.getDeviceType(),scanMessage.getVersion()).getRightImg();
            quantity = scanMessage.getRightDeviceQuantity();
            ProductDesign right = fillProductDesign(scanMessage, action, isCharging, quantity, scene, failedRes);
            secondItem.setFirstProduct(right);  //Default second speaker product design
        }

        itemList.add(firstItem);
        if (secondItem != null) {
            itemList.add(secondItem);
        }
        return itemList;
    }

    private boolean isContainsInterceptor(String address) {
        boolean ret = false;
        if (BluetoothAdapter.checkBluetoothAddress(address)) {
            ret = interceptor.contains(address);
        }
        return ret;
    }

    private String getUrlKey(String url, String scene) {
        return url + "_" + scene;
    }

    public void handleGetProductMessage(List<ProductDesignMessage> response, BleScanMessage scanMessage,
                                        List<ProductDesignItem> dataList, OnServiceUpdateCallback callback) {
        if (response != null && response.size() > 0) {
            if (hashTaskList == null || hashTaskList.size() == 0) { //Record the loading task
                hashTaskList = new HashSet<>();
                for (ProductDesignMessage data : response) {
                    if (!TextUtils.isEmpty(data.getUrl())) {
                        hashTaskList.add(data.getHash());
                    }
                }
            }
            for (final ProductDesignMessage message : response) {
                ProductDesign design = ProductUtil.findProductDesign(dataList, message.getScene());
                String url = message.getUrl();
                if (!TextUtils.isEmpty(url)) {
                    String outPathUrl = ProductUtil.formatOutPath(mContext, scanMessage.getVid(), scanMessage.getUid(), scanMessage.getPid(),
                            message.getScene(), message.getHash(), message.getType());
                    if (FileUtil.checkFileExist(outPathUrl)) { //Check whether the file exists
                        if (design != null && !outPathUrl.equals(design.getImageUrl())) {
                            design.setImageUrl(outPathUrl);
                            if (ProductDesignMessage.TYPE_GIF.equals(message.getType())) {
                                design.setGif(true);
                            }
                            if (callback != null) {
                                callback.onUpdate(design);
                            }
                        }
                        if (ProductModel.MODEL_PRODUCT_MESSAGE.getValue().equals(message.getScene())) {
                            JL_Log.w(TAG, "update json: " + outPathUrl);
                            byte[] data = FileUtil.getBytes(outPathUrl);
                            String json = new String(data).trim();
                            ProductUtil.saveProductMessage(mContext, scanMessage.getVid(), scanMessage.getUid(), scanMessage.getPid(), json);
                        }
                        removeTaskList(scanMessage.getEdrAddr(), message.getHash());
                    } else { //File does not exist; download it
                        String fileUrl = ProductUtil.findCacheDesign(mContext, scanMessage.getVid(), scanMessage.getUid(), scanMessage.getPid(), message.getScene());
                        if (!TextUtils.isEmpty(fileUrl) && FileUtil.checkFileExist(fileUrl)) { //Delete the old product image
                            JL_Log.w(TAG, "old file path : " + fileUrl);
                            FileUtil.deleteFile(new File(fileUrl));
                        }
                        if (!isContainsInterceptor(getUrlKey(url, message.getScene()))) {
                            interceptor.add(getUrlKey(url, message.getScene()));
                            downloadFile(url, outPathUrl, message, design, scanMessage, callback);
                        } else {
                            JL_Log.d(TAG, "url is exist. url : " + url);
                        }
                    }
                }
            }
        }
    }

    private void downloadFile(final String url, final String outPathUrl, final ProductDesignMessage message, final ProductDesign design,
                              final BleScanMessage scanMessage, final OnServiceUpdateCallback callback) {
        JL_HttpClient.getInstance().downloadFile(url, outPathUrl, new IDownloadListener() {

            @Override
            public void onStart(String startPath) {
                JL_Log.i(TAG, "requestProductDesign :: downloadFile onStart. startPath = " + startPath);
            }

            @Override
            public void onProgress(float progress) {

            }

            @Override
            public void onStop(String outputPath) {
                JL_Log.w(TAG, "requestProductDesign :: downloadFile onStop. outputPath = " + outputPath);
                removeTaskList(scanMessage.getEdrAddr(), message.getHash());
                if (ProductModel.MODEL_PRODUCT_MESSAGE.getValue().equals(message.getScene())) {
                    byte[] data = FileUtil.getBytes(outputPath);
                    String json = new String(data).trim();
                    JL_Log.w(TAG, "requestProductDesign :: length = " + json.getBytes().length);
                    ProductUtil.saveProductMessage(mContext, scanMessage.getVid(), scanMessage.getUid(), scanMessage.getPid(), json);
                    return;
                }
                if (design != null) {
                    design.setImageUrl(outPathUrl);
                    design.setGif(ProductUtil.isGifFile(outPathUrl));
                    if (callback != null) {
                        callback.onUpdate(design);
                    }
                }
                /*ImageCompress.getInstance().compress(mContext, outputPath, new IActionCallback<String>() {
                    @Override
                    public void onSuccess(String path) {
                        if (design != null) {
                            design.setImageUrl(path);
                            design.setGif(ProductUtil.isGifFile(path));
                            if (callback != null) {
                                callback.onUpdate(design);
                            }
                        }
                    }

                    @Override
                    public void onError(BaseError error) {
                        if (design != null) {
                            design.setImageUrl(outputPath);
                            design.setGif(ProductUtil.isGifFile(outputPath));
                            if (callback != null) {
                                callback.onUpdate(design);
                            }
                        }
                    }
                });*/
                interceptor.remove(getUrlKey(url, message.getScene()));
            }

            @Override
            public void onError(int code, String msg) {
                JL_Log.e(TAG, "requestProductDesign :: download error : code = " + code + ",message = " + msg);
                if (callback != null) {
                    callback.onError(code, msg);
                }
                interceptor.remove(getUrlKey(url, message.getScene()));
            }
        });
    }
}
