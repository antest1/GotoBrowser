package com.antest1.gotobrowser.Helpers;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;

public interface K3dMetadataApi {
    @GET("gh/laplamgor/kantai3d-depth-maps@master/metadata2.md")
    Call<ResponseBody> getMetadata();
}
