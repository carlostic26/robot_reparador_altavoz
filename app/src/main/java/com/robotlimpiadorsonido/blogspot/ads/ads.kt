package com.robotlimpiadorsonido.blogspot.ads

import com.robotlimpiadorsonido.blogspot.BuildConfig

class Ads {

  companion object {
    val instance = Ads()
  }

  // Prod
  val appId: String = "ca-app-pub-4336409771912215~5123789343"
  val banner: String = "ca-app-pub-4336409771912215/9219264252"
  val interstitial: String = "ca-app-pub-4336409771912215/3583794199"
  // val openApp: String = "ca-app-pub-4336409771912215/4138844889" // no se usa
  val rewarded: String = "ca-app-pub-4336409771912215/6965617800"
  
  val appId: String = BuildConfig.ADMOB_APP_ID
  val banner: String = BuildConfig.ADMOB_BANNER_ID
  val interstitial: String = BuildConfig.ADMOB_INTERSTITIAL_ID
  val rewarded: String = BuildConfig.ADMOB_REWARDED_ID
}

  // Test
/*   val banner: String = "ca-app-pub-3940256099942544/9214589741"
  val interstitial: String = "ca-app-pub-3940256099942544/1033173712"
  val rewarded: String = "ca-app-pub-3940256099942544/5224354917" */

}
