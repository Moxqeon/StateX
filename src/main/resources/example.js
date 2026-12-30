//状态的内部ID
var key = "example"

//状态在占位符中的名字
var name = "示例状态"

//状态种类，GOOD(好) BAD(坏)  NEUTRAL(中立)
var type = Type.BAD

/*如果实体拥有这个状态，每tick都会执行一遍此函数
  entity指实体本身
  duration指状态剩余时间
  layers指状态层数
*/
function tick(entity, data) {

}

function asyncTick(entity, data) {
    if(!(data.getDuration  % 40)) {
        var maxHealth = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()
        var newHealth = entity.getHealth() - maxHealth / 3
        entity.damage(0.000000000000000000000000000000000000000000000701)
        if(newHealth > 0) {
            entity.setHealth(newHealth)
        } else {
            entity.setHealth(0)
        }
    }
}

//(可选)状态每tick自然衰减的duration, 默认为1
//(Optional)The natural decrease of duration every tick, which is 1 by default
var naturalDecrease = 1

/*(可选)一个存储需要监听事件的表
  键为类名
  值为监听器优先度
*/
/*(Optional)A map which contains the event you want to listen
  The key is the class of the event
  The value is the priority of the listener
*/
var events = {
    "org.bukkit.event.player.PlayerInteractEvent": EventPriority.HIGHEST
}

//(可选)监听器的实现函数
//必须用"on+事件名"作为函数名
//如果你做过Bukkit编程，还是挺熟悉的吧 ;)
//(Optional)The implementing function of the listener
//Must be name by "on+<EventName>"
//If you are able to code a bukkit plugin, this should be easy ;)
function onPlayerInteractEvent(event){
    var action = event.getAction()
        if(ActionUtil.isInAir(action)) {
            event.getPlayer().sendMessage(action.toString())
        }
}
