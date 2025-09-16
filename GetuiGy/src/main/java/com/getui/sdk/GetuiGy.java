package com.getui.sdk;

import org.json.JSONException;
import org.json.JSONObject;

import com.eclipsesource.v8.debug.StepAction;
import com.g.gysdk.GYManager;
import com.g.gysdk.GYResponse;
import com.g.gysdk.GyCallBack;
import com.g.gysdk.GyConfig;
import com.uzmap.pkg.uzcore.UZWebView;
import com.uzmap.pkg.uzcore.annotation.UzJavascriptMethod;
import com.uzmap.pkg.uzcore.uzmodule.UZModule;
import com.uzmap.pkg.uzcore.uzmodule.UZModuleContext;

import android.util.Log;

/**
 * @author ysh
 * @version V 1.0
 * @package_name com.getui.sdk
 * @file_name GetuiGy.java
 * @creat 2014-12-17
 */
public class GetuiGy extends UZModule {

    private static UZModuleContext mCommonCallback;
    private GYResponse gyResponse;
    private int preLoginTimeout;
    private int loginTimeout;
    private final String TAG ="GetuiGy";

    /**
     * @param webView
     */
    public GetuiGy(UZWebView webView) {
        super(webView);
    }

    public static UZModuleContext getCommonCallback() {
        return mCommonCallback;
    }

    /**
     * 初始化个推SDK <strong>函数</strong>
     * 该函数映射至Javascript中getuiSDK对象的initialize函数
     * <strong>JS Example：</strong>
     * gySDK.initialize();
     *
     * @param moduleContext (Required)
     */
    @UzJavascriptMethod
    public void jsmethod_initialize(final UZModuleContext moduleContext) {
        mCommonCallback = moduleContext;
    }

    @UzJavascriptMethod
    public void jsmethod_preSetParams(final UZModuleContext moduleContext) {
        boolean isDebug = "1".equals(moduleContext.optString("debug"));
        GYManager.getInstance().setDebug(isDebug);
//        GYManager.getInstance().setELoginDebug(isDebug);
        try {
            preLoginTimeout = Integer.parseInt(moduleContext.optString("preLoginTimeout"))*1000;

            Log.d(TAG , "preLoginTimeout = "+preLoginTimeout);
        } catch (Throwable e) {
            // 保持默认值
        }

        try {
            loginTimeout = Integer.parseInt(moduleContext.optString("loginTimeout"))*1000;
            Log.d(TAG , "loginTimeout = "+loginTimeout);
        } catch (Throwable e) {
            // 保持默认值
        }
    }

    @UzJavascriptMethod
    public void jsmethod_startSdk(final UZModuleContext moduleContext) {
        GYManager.getInstance().init(GyConfig.with(context().getApplicationContext())
                .callBack(new GyCallBack() {
                    @Override
                    public void onSuccess(GYResponse gyResponse) {
                        GetuiGy.this.gyResponse = gyResponse;
                        if (mCommonCallback != null) {
                            JSONObject ret = createSuccessResult("GYSDKStartFinish", gyResponse);
                            try {
                                ret.put("gtcid", gyResponse.getGyuid() != null ? gyResponse.getGyuid() : "");
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            mCommonCallback.success(ret);
                        }
                    }

                    @Override
                    public void onFailed(GYResponse gyResponse) {
                        if (mCommonCallback != null) {
                            JSONObject ret = createErrorResult(gyResponse);
                            mCommonCallback.error(ret);
                        }
                    }
                }).build());
    }

    @UzJavascriptMethod
    public void jsmethod_gyuid(final UZModuleContext moduleContext) {
        if (gyResponse != null) {
            JSONObject ret = createSuccessResult(null);
            try {
                ret.put("data", gyResponse.getGyuid());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            moduleContext.success(ret);
        } else {
            JSONObject ret = createErrorResult(-100, "请先预登录");
            moduleContext.error(ret);
        }
    }

    //IOS 获取运营商数据
    @UzJavascriptMethod
    public void jsmethod_getCurrentCarrierCount(final UZModuleContext moduleContext) {
        // 功能已注释，保持原样
        moduleContext.success(createErrorResult(-100, "Android不支持"));
    }

    //IOS 获取网络
    @UzJavascriptMethod
    public void jsmethod_currentNetworkInfo(final UZModuleContext moduleContext) {
        // 功能已注释，保持原样
        moduleContext.success(createErrorResult(-100, "Android不支持"));
    }

    @UzJavascriptMethod
    public void jsmethod_preGetToken(final UZModuleContext moduleContext) {
        GYManager.getInstance().ePreLogin(preLoginTimeout, new GyCallBack() {
            @Override
            public void onSuccess(GYResponse gyResponse) {
                Log.d("TAG",gyResponse.getMsg());
                JSONObject ret = createSuccessResult(gyResponse);
                moduleContext.success(ret);
            }

            @Override
            public void onFailed(GYResponse gyResponse) {
                JSONObject ret = createErrorResult(gyResponse);
                moduleContext.error(ret);
            }
        });
    }

    @UzJavascriptMethod
    public void jsmethod_isPreGettedTokenValidate(final UZModuleContext moduleContext) {
        JSONObject ret = createSuccessResult(null);
        try {
            ret.put("data", GYManager.getInstance().isPreLoginResultValid());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        moduleContext.success(ret);
    }

    //清理预登录数据
    @UzJavascriptMethod
    public void jsmethod_deletePreResultCache(final UZModuleContext moduleContext) {
        moduleContext.success(createErrorResult(-100, "Android不支持"));
    }

    @UzJavascriptMethod
    public void jsmethod_login(final UZModuleContext moduleContext) {
        GYManager.getInstance().login(loginTimeout, null, new GyCallBack() {
            @Override
            public void onSuccess(GYResponse response) {
                JSONObject ret = createSuccessResult(response);
                moduleContext.success(ret);
            }

            @Override
            public void onFailed(GYResponse response) {
                JSONObject ret = createErrorResult(response);
                moduleContext.error(ret);
            }
        });
    }

    @UzJavascriptMethod
    public void jsmethod_getPhoneVerifyToken(final UZModuleContext moduleContext) {
        GYManager.getInstance().getVerifyToken(
                moduleContext.optString("phone"),
                moduleContext.optInt("timeout", 8000),
                new GyCallBack() {
                    @Override
                    public void onSuccess(GYResponse gyResponse) {
                        JSONObject ret = createSuccessResult(gyResponse);

                        moduleContext.success(ret);
                    }

                    @Override
                    public void onFailed(GYResponse gyResponse) {
                        JSONObject ret = createErrorResult(gyResponse);
                        moduleContext.error(ret);
                    }
                });
    }

    @UzJavascriptMethod
    public void jsmethod_checkPhoneNumber(final UZModuleContext moduleContext) {
        GYManager.getInstance().verifyPhoneNumber(
                moduleContext.optString("accessCode"),
                moduleContext.optString("processId"),
                moduleContext.optString("pn"),
                moduleContext.optInt("operatorType"),
                new GyCallBack() {
                    @Override
                    public void onSuccess(GYResponse gyResponse) {
                        JSONObject ret = createSuccessResult(gyResponse);
                        moduleContext.success(ret);
                    }

                    @Override
                    public void onFailed(GYResponse gyResponse) {
                        JSONObject ret = createErrorResult(gyResponse);
                        moduleContext.error(ret);
                    }
                });
    }

    @UzJavascriptMethod
    public void jsmethod_getVersion(final UZModuleContext moduleContext) {
        JSONObject ret = createSuccessResult(null);
        try {
            ret.put("data", GYManager.getInstance().getVersion());
            moduleContext.success(ret);
        } catch (Throwable e) {
            JSONObject errorRet = createErrorResult(-100, "获取版本失败");
            moduleContext.error(errorRet);
        }
    }

    /**
     * 创建标准格式的JSON响应对象
     */
    private JSONObject toStandardJSON(GYResponse response) {
        JSONObject json = new JSONObject();
        try {
            json.put("gyuid", response.getGyuid());
            json.put("success", response.isSuccess());
            json.put("code", response.getCode());
            json.put("operator", response.getOperator());
            json.put("msg", response.getMsg() != null ? response.getMsg() : "");
        } catch (JSONException e) {
            // 忽略异常
        }
        return json;
    }

    /**
     * 创建成功响应的JSON对象
     */
    private JSONObject createSuccessResult(GYResponse gyResponse) {
        return createSuccessResult(null, gyResponse);
    }

    /**
     * 创建带类型的成功响应的JSON对象
     */
    private JSONObject createSuccessResult(String type, GYResponse gyResponse) {
        JSONObject ret = new JSONObject();
        try {
            ret.put("result", 1);
            if (type != null) {
                ret.put("type", type);
            }
            if (gyResponse != null) {
                ret.put("data", toStandardJSON(gyResponse));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return ret;
    }

    /**
     * 创建错误响应的JSON对象
     */
    private JSONObject createErrorResult(int code, String message) {
        JSONObject ret = new JSONObject();
        try {
            ret.put("result", 0);
            ret.put("type", "error");
            ret.put("msg", message);
            ret.put("code", code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return ret;
    }

    /**
     * 根据GYResponse创建错误响应的JSON对象
     */
    private JSONObject createErrorResult(GYResponse gyResponse) {
        JSONObject ret = new JSONObject();
        try {
            ret.put("result", 0);
            ret.put("data", toStandardJSON(gyResponse));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return ret;
    }
}