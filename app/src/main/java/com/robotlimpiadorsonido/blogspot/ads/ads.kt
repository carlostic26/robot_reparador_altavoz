package com.robotlimpiadorsonido.blogspot.ads

import com.robotlimpiadorsonido.blogspot.BuildConfig

class Ads {

  companion object {
    val instance = Ads()
  }

  val appId: String = BuildConfig.ADMOB_APP_ID
  val banner: String = BuildConfig.ADMOB_BANNER_ID
  val interstitial: String = BuildConfig.ADMOB_INTERSTITIAL_ID
  val rewarded: String = BuildConfig.ADMOB_REWARDED_ID
}

