package xuganquan.app.recordtodaydid

import xuganquan.app.recordtodaydid.dialog.RecordItemDataBuffer


data class DC_mainlist(
    var title:String,
    var number:Int,
    var tableName:String
)
data class DC_record(
    var title:String,
    var tableName:String,
    var dateStr: String,
    var countArray: ArrayList<Int>,
    var lasttimeStr:String,
    var indexInt:Int
)

data class DC_select_item(
    var tableName:String,
    var isSeleted: Boolean
)

data class OptionData(
    var language:String="sys",

    var run_version:Long=0,

    var update_auto_enable:Boolean=true,
    var update_auto_last_time:Long=0L

)


object MyData{
     var record_list:MutableList<DC_mainlist> =ArrayList<DC_mainlist>()
     var nowDateStr=TimeUtil.getNowDateStr()
     var calendarDate:String=nowDateStr

    fun loadList(dateStr:String){
        RecordItemDataBuffer.RECORDS.clear()
        record_list.clear()
        val ret=MySQLite.selectMainList(MyData.record_list)
        if(0==ret){
            MySQLite.deleteTable(MySQLite.C_main_table_name)
            MySQLite.createMainList()
        }

        for (rl in MyData.record_list){
            val record=DC_record(rl.title,rl.tableName,dateStr,ArrayList<Int>()," ",-1)
            var ret=MySQLite.selectRecord(rl.tableName,dateStr,record)
            if(0==ret){
                MySQLite.createRecordTable(rl.tableName,rl.number)
                val retInt=MySQLite.insertRecord(rl.tableName,dateStr,record.countArray," ",-1)
                if(-1L!=retInt) {
                    ret = MySQLite.selectRecord(rl.tableName, dateStr, record)

                }else {
                    continue
                }
            }
            if(ret>0) {
                RecordItemDataBuffer.RECORDS.add(record)
            }
        }
    }
}







