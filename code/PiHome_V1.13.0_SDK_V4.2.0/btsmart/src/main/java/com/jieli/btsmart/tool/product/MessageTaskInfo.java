package com.jieli.btsmart.tool.product;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.jl_http.bean.JL_Response;
import com.jieli.jl_http.bean.ProductDesignMessage;
import com.jieli.jl_http.util.HttpCode;
import com.jieli.jl_http.util.HttpUtil;

import java.io.IOException;

import retrofit2.Response;

/**
 * @author : chensenhua
 * @e-mail : chensenhua@zh-jieli.com
 * @date : 2020/12/9 8:53 AM
 * @desc : Download the product resource path summary file
 */
class MessageTaskInfo extends TaskInfo {


    public MessageTaskInfo(BleScanMessage bleScanMessage) {
        super(bleScanMessage);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (!(obj instanceof MessageTaskInfo)) return false;
        return Util.toDesignKey(bleScanMessage).equals(Util.toDesignKey(((MessageTaskInfo) obj).bleScanMessage));
    }

    @Override
    protected void execute() throws IOException {
        requestMessage();
    }


    private void requestMessage() throws IOException {
        Response<String> response = httpApi.requestProductDesign(bleScanMessage.getUid(), bleScanMessage.getPid()).execute();
        if (!response.isSuccessful()) {
            throw new IOException("Server request failed");
        }
        JL_Response<ProductDesignMessage[]> jl_response = HttpUtil.parseJsonData(response.body(), ProductDesignMessage.class);
        JL_Log.d(tag, "Received message -->>>" + jl_response+"\n"+bleScanMessage);
        if (jl_response.getCode() != HttpCode.HTTP_RESPONSE_CODE_OK && jl_response.getCode() != HttpCode.HTTP_RESPONSE_CODE_DEFAULT) {
            if (jl_response.getCode() == 500) {
                //This state can happen when the pid/uid is abnormal or the server has not uploaded the file; the task can be considered complete.
                return;
            } else {
                throw new IOException("Server request error: code = " + jl_response.getCode() + "");//If code == 500, either the pid/uid is wrong or the file was not uploaded; it can be ignored, since retrying will not help
            }
        }
        Gson gson = new Gson();
        for (ProductDesignMessage message : jl_response.getData()) {
            //If it is a JSON file, download it proactively; image resources rely on the Glide cache
            if (message.getType().equalsIgnoreCase("json")) {
                taskManager.addTask(new DownloadTaskInfo(bleScanMessage, message));
            } else {
                String json = gson.toJson(message);
                Util.save(Util.toResKey(bleScanMessage, message.getScene()), json);
            }
        }
        taskManager.getListenerHandler().onImageUrlUpdate(bleScanMessage);
    }
}