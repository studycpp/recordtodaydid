package xuganquan.app.recordtodaydid

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import xuganquan.app.recordtodaydid.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MyConfig.initialContext(applicationContext)
        MyConfig.loadAllConfig()
        MyConfig.checkAndJustConfig()
        LocaleHelper.updateLanguage(this,MyConfig.theData.language)



        ////基本数据
        val packageInfo=packageManager.getPackageInfo(MyConst.C_app_name,0)
        if (MyConfig.theData.run_version!=packageInfo.longVersionCode) {

            MyConfig.theData.run_version=packageInfo.longVersionCode
            MyConfig[MyConfig.C_run_version]=packageInfo.longVersionCode

        }

        getSupportActionBar()?.hide()

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_client)
        /*
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.

        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home, R.id.navigation_option, R.id.navigation_about
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        */
        navView.setupWithNavController(navController)
        ////////for language/////////////////////////////////////////////////////////////////
        val theMenu=navView.getMenu()
        theMenu.getItem(0).title=getString(R.string.title_home)
        theMenu.getItem(1).title=getString(R.string.title_option)
        theMenu.getItem(2).title=getString(R.string.title_about)
        /////////////////////////////////////////////////////////////////////////
        val dbStream=assets.open( MyConst.C_db_name)
        ////MyFileUtil.saveStreamToFile(dbStream, MyApplication.appDBPath)
        if(-1L==MyFileUtil.fileIsExists(MyApplication.appDBPath)){
            MyFileUtil.saveStreamToFile(dbStream, MyApplication.appDBPath)

        }
        dbStream.close()

        //可否打开
        if(!MySQLite.OpenDB()) {
            finish()
            System.exit(0)
        }

        MyData.loadList(MyData.nowDateStr)

    }

    override fun onDestroy() {
        MySQLite.closeDB()
        super.onDestroy()
    }
}



