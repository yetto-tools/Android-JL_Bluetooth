package com.jieli.btsmart.demo.translation;

import android.bluetooth.BluetoothDevice;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.bean.translation.AudioData;
import com.jieli.bluetooth.bean.translation.TranslationMode;
import com.jieli.bluetooth.bean.translation.TranslationResult;
import com.jieli.bluetooth.constant.Constants;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.RcspOpImpl;
import com.jieli.bluetooth.impl.rcsp.translation.TranslationImpl;
import com.jieli.bluetooth.interfaces.rcsp.translation.AITranslationCallback;
import com.jieli.bluetooth.interfaces.rcsp.translation.IAITranslationApi;
import com.jieli.bluetooth.interfaces.rcsp.translation.TranslationCallback;
import com.jieli.jl_audio_decode.callback.OnDecodeStreamCallback;
import com.jieli.jl_audio_decode.callback.OnEncodeStreamCallback;
import com.jieli.jl_audio_decode.exceptions.OpusException;
import com.jieli.jl_audio_decode.opus.OpusManager;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * TranslationInitDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Translation feature initialization example code
 * @since 2025/1/5
 */
class TranslationInitDemo {

    private TranslationImpl translationImpl = null;

    void initByCustomAITranslation() {
        final RcspOpImpl rcspOp = RCSPController.getInstance().getRcspOp();
        translationImpl = new TranslationImpl(rcspOp,
                new CustomAITranslation());
        boolean isSupportTranslation = translationImpl.isSupportTranslation();
        if (!isSupportTranslation) { //Translation feature not supported
            translationImpl.destroy();
            translationImpl = null;
            return;
        }
        //Add the translation event callback
        translationImpl.addTranslationCallback(new TranslationCallback() {
            @Override
            public void onModeChange(@NonNull BluetoothDevice device, @NonNull TranslationMode mode) {
                //Callback: translation mode changed
            }

            @Override
            public void onReceiveAudioData(@NonNull BluetoothDevice device, @NonNull AudioData audioData) {
                //Callback: received audio data
            }

            @Override
            public void onError(BluetoothDevice device, int code, String message) {
                //Callback: error event
            }
        });
    }

    void initByCustomTranslationFlow() {
        final RcspOpImpl rcspOp = RCSPController.getInstance().getRcspOp();
        translationImpl = new TranslationImpl(rcspOp, null);
        boolean isSupportTranslation = translationImpl.isSupportTranslation();
        if (!isSupportTranslation) { //Translation feature not supported
            translationImpl.destroy();
            translationImpl = null;
            return;
        }
        //Add the translation event callback
        translationImpl.addTranslationCallback(new TranslationCallback() {
            @Override
            public void onModeChange(@NonNull BluetoothDevice device, @NonNull TranslationMode mode) {
                //Callback: translation mode changed
                //Handle the various modes yourself
                switch (mode.getMode()) {
                    case TranslationMode.MODE_IDLE: {
                        //Idle mode
                        break;
                    }
                    case TranslationMode.MODE_RECORD: {
                        //Recording mode
                        break;
                    }
                    case TranslationMode.MODE_RECORDING_TRANSLATION: {
                        //Recording translation mode
                        break;
                    }
                    case TranslationMode.MODE_CALL_TRANSLATION: {
                        //Call translation mode
                        break;
                    }
                    case TranslationMode.MODE_AUDIO_TRANSLATION: {
                        //Audio/video translation mode
                        break;
                    }
                    case TranslationMode.MODE_FACE_TO_FACE_TRANSLATION: {
                        //Face-to-face translation mode
                        break;
                    }
                    case TranslationMode.MODE_CALL_TRANSLATION_WITH_STEREO: {
                        //Call translation stereo mode
                        break;
                    }
                    case TranslationMode.MODE_CALL_RECORD: {
                        //Call recording mode
                        break;
                    }
                }
            }

            @Override
            public void onReceiveAudioData(@NonNull BluetoothDevice device, @NonNull AudioData audioData) {
                //Callback: received audio data
                final TranslationMode mode = translationImpl.getTranslationMode();
                if (null == mode || mode.getMode() == TranslationMode.MODE_IDLE) return;
                //Handle the various modes yourself
                switch (mode.getMode()) {
                    case TranslationMode.MODE_IDLE: {
                        //Idle mode
                        break;
                    }
                    case TranslationMode.MODE_RECORD: {
                        //Recording mode
                        break;
                    }
                    case TranslationMode.MODE_RECORDING_TRANSLATION: {
                        //Recording translation mode
                        break;
                    }
                    case TranslationMode.MODE_CALL_TRANSLATION: {
                        //Call translation mode
                        break;
                    }
                    case TranslationMode.MODE_AUDIO_TRANSLATION: {
                        //Audio/video translation mode
                        break;
                    }
                    case TranslationMode.MODE_FACE_TO_FACE_TRANSLATION: {
                        //Face-to-face translation mode
                        break;
                    }
                    case TranslationMode.MODE_CALL_TRANSLATION_WITH_STEREO: {
                        //Call translation stereo mode
                        break;
                    }
                    case TranslationMode.MODE_CALL_RECORD: {
                        //Call recording mode
                        break;
                    }
                }
            }

            @Override
            public void onError(BluetoothDevice device, int code, String message) {
                //Callback: error event
            }
        });
    }


    private void destroyTranslationImpl() {
        if (null != translationImpl) {
            translationImpl.destroy();
            translationImpl = null;
        }
    }

    /**
     * Custom AI cloud translation feature implementation
     */
    public static class CustomAITranslation implements IAITranslationApi {

        private AITranslationCallback translationCallback;

        /**
         * OPUS decoder
         */
        private OpusManager opusDecoder;

        /**
         * OPUS encoder
         */
        private OpusManager opusEncoder;

        /**
         * Whether translation is in progress
         */
        private boolean isWorking = false;

        /**
         * Current translation mode info
         */
        private TranslationMode currentMode;

        @Override
        public boolean isWorking() {
            return isWorking;
        }

        @Override
        public void startTranslating(@NonNull TranslationMode mode, @NonNull AITranslationCallback callback) {
            //Run the AI cloud translation task based on the translation mode info
            currentMode = mode;
            translationCallback = callback;
            isWorking = true;
            initOpusEncoder();
            startOpusDecode();
        }

        @Override
        public void stopTranslating() {
            //Stop translation
            destroyOpusEncoder();
            stopOpusDecode();
            currentMode = null;
            translationCallback = null;
            isWorking = false;
        }

        @Override
        public void writeAudio(@NonNull AudioData audioData) {
            //The translation task must be run based on the audio source
            //For example: call translation has uplink data and downlink data
            final TranslationMode mode = currentMode;
            if (mode == null) return;
            if (mode.getMode() == TranslationMode.MODE_CALL_TRANSLATION) {
                if (audioData.getSource() == AudioData.SOURCE_E_SCO_UP_LINK) { //Uplink data
                    //Decode uplink data
                } else if (audioData.getSource() == AudioData.SOURCE_E_SCO_DOWN_LINK) { //Downlink data
                    //Decode downlink data
                }
            } else {
                //Decode data
            }
        }

        private void startOpusDecode() {
            if (null == opusDecoder) {
                try {
                    opusDecoder = new OpusManager();
                } catch (OpusException e) {
                    e.printStackTrace();
                }
            }
            final OpusManager decoder = opusDecoder;
            if (decoder != null) {
                if (decoder.isDecodeStream()) {
                    decoder.stopDecodeStream();
                }
                decoder.startDecodeStream(new OnDecodeStreamCallback() {
                    @Override
                    public void onDecodeStream(byte[] bytes) {
                        //Decoding succeeded (streaming)
                        //Upload the streaming PCM data to the AI cloud for semantic analysis and translation
                        //Encode the translation result and the TTS audio as OPUS data, then call back to the SDK via AITranslationCallback#onTranslateResult(result)
                    }

                    @Override
                    public void onStart() {
                        //Decoding started
                    }

                    @Override
                    public void onComplete(String path) {
                        //Decoding ended
                    }

                    @Override
                    public void onError(int code, String message) {
                        //Decoding failed
                    }
                });
            }
        }

        private void stopOpusDecode() {
            final OpusManager decoder = opusDecoder;
            if (null == decoder) return;
            if (decoder.isDecodeStream()) {
                decoder.stopDecodeStream();
            }
            opusDecoder = null;
        }

        private void initOpusEncoder() {
            if (null == opusEncoder) {
                try {
                    opusEncoder = new OpusManager();
                } catch (OpusException e) {
                    e.printStackTrace();
                }
            }
        }

        private void destroyOpusEncoder() {
            if (null != opusDecoder) {
                opusEncoder.release();
            }
            opusEncoder = null;
        }

        private void pushTranslationResult(byte[] ttsData) {
            final OpusManager encoder = opusEncoder;
            if (null == encoder) return;
            //Save the TTS data as a TTS file; omitted
            encoder.encodeFile(
                    "your TTS file save path (xxx.pcm)", //Only PCM files are accepted
                    "encoded output file path (xxx.opus)",
                    new OnEncodeStreamCallback() {
                        @Override
                        public void onEncodeStream(byte[] bytes) {
                            //Callback: encoded data (streaming)
                        }

                        @Override
                        public void onStart() {
                            //Callback: encoding started
                        }

                        @Override
                        public void onComplete(String path) {
                            //Callback: encoding succeeded
                            if (null == path) return;
                            byte[] opusData = readFileData(path);
                            if (opusData.length == 0) return;
                            //Build the translation result data
                            AudioData audioData = new AudioData(
                                    AudioData.SOURCE_DEVICE_MIC,
                                    Constants.AUDIO_TYPE_OPUS,
                                    opusData
                            );
                            //Notify the SDK to send the data
                            if (null != translationCallback) {
                                translationCallback.onTranslateResult(
                                        new TranslationResult()
                                                .setId(1) //Translation task sequence number
                                                .setTranslationTTSData(audioData)
                                );
                            }

                        }

                        @Override
                        public void onError(int code, String message) {
                            //Callback: encoding failed
                        }
                    });
        }

        private byte[] readFileData(String filePath) {
            byte[] output = new byte[0];
            try {
                InputStream input = new FileInputStream(filePath);
                output = new byte[input.available()];
                int size = input.read(output);
                input.close();
                return Arrays.copyOf(output, size);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return output;
        }
    }


}