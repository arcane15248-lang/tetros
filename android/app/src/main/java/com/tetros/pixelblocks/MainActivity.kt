package com.tetros.pixelblocks

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import kotlin.math.max
import kotlin.random.Random

class MainActivity : Activity() {
    private data class Piece(val shape: Array<Pair<Int,Int>>, val color: Int)
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor = Color.rgb(16,27,43); window.navigationBarColor = Color.rgb(16,27,43); setContentView(GameView()) }
    inner class GameView : View(this) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val bg = color("#101b2b"); private val panel = color("#203242"); private val muted = color("#91a6ad"); private val lime = color("#c9ef8b"); private val white = color("#edf3e6")
        private val colors = intArrayOf(color("#a9dc88"),color("#eeb98c"),color("#88c9c5"),color("#d3a5d7"),color("#e9d17f"))
        private val shapes = listOf(
            arrayOf(0 to 0), arrayOf(0 to 0,1 to 0), arrayOf(0 to 0,1 to 0,2 to 0), arrayOf(0 to 0,0 to 1,0 to 2),
            arrayOf(0 to 0,1 to 0,2 to 0,3 to 0), arrayOf(0 to 0,0 to 1,0 to 2,0 to 3), arrayOf(0 to 0,1 to 0,0 to 1,1 to 1),
            arrayOf(0 to 0,0 to 1,0 to 2,1 to 2), arrayOf(1 to 0,1 to 1,1 to 2,0 to 2), arrayOf(0 to 0,1 to 0,2 to 0,1 to 1),
            arrayOf(0 to 0,1 to 0,1 to 1,2 to 1), arrayOf(1 to 0,2 to 0,0 to 1,1 to 1),
            arrayOf(0 to 0,1 to 0,2 to 0,0 to 1,1 to 1,2 to 1), arrayOf(0 to 0,1 to 0,2 to 0,0 to 1,1 to 1,2 to 1,0 to 2,1 to 2,2 to 2))
        private var board = Array(8) { IntArray(8) }; private var pieces = arrayOfNulls<Piece>(3)
        private var score = 0; private var best = getPreferences(MODE_PRIVATE).getInt("best",0); private var selected = -1; private var previewX = -1; private var previewY = -1; private var dragging = false; private var ended = false
        private var scaleFactor = 1f; private var offsetX = 0f; private var offsetY = 0f
        init { deal(); isFocusable = true }
        private fun color(s:String)=Color.parseColor(s)
        private fun rect(c:Canvas,x:Float,y:Float,w:Float,h:Float,col:Int,r:Float=0f) { paint.color=col; c.drawRoundRect(x,y,x+w,y+h,r,r,paint) }
        private fun text(c:Canvas,s:String,x:Float,y:Float,size:Float,col:Int,bold:Boolean=false) { paint.color=col; paint.textSize=size; paint.typeface=if(bold) android.graphics.Typeface.create("sans-serif",1) else android.graphics.Typeface.create("sans-serif",0); c.drawText(s,x,y,paint) }
        private fun tile(c:Canvas,x:Float,y:Float,s:Float,col:Int,alpha:Int=255) { paint.alpha=alpha; rect(c,x+2,y+3,s-4,s-4,color("#10232d")); rect(c,x+3,y+2,s-6,s-7,col); rect(c,x+5,y+4,s-10,3f,color("#d7efcc")); rect(c,x+5,y+4,3f,s-10,color("#d7efcc")); rect(c,x+5,y+s-9,s-10,3f,color("#527a71")); paint.alpha=255 }
        override fun onDraw(canvas:Canvas) { super.onDraw(canvas); canvas.drawColor(bg); scaleFactor=min(width/520f,height/970f); offsetX=(width-520*scaleFactor)/2; offsetY=(height-970*scaleFactor)/2; canvas.save(); canvas.translate(offsetX,offsetY); canvas.scale(scaleFactor,scaleFactor); val c=canvas
            rect(c,22f,18f,37f,37f,lime,2f); text(c,"✦",29f,45f,25f,bg,true); text(c,"PIXEL",70f,35f,17f,white,true); text(c,"BLOCKS",124f,35f,17f,lime,true); text(c,"UN PEQUEÑO GRAN RETO",70f,50f,9f,muted,true); rect(c,452f,18f,44f,40f,panel,6f); text(c,"↻",462f,47f,27f,white)
            rect(c,22f,75f,7f,7f,lime); text(c,"MODO CLÁSICO",38f,83f,10f,lime,true); text(c,"Piensa. Coloca.",22f,124f,34f,white,true); text(c,"Despeja.",22f,162f,34f,lime,true); text(c,"Un bloque a la vez, a tu propio ritmo.",22f,187f,14f,muted); text(c,"✳",432f,140f,42f,color("#e7c681"))
            rect(c,22f,207f,231f,67f,panel,8f); rect(c,263f,207f,233f,67f,panel,8f); text(c,"PUNTUACIÓN",36f,228f,10f,muted,true); text(c,"$score",36f,258f,26f,white,true); text(c,"MEJOR MARCA",278f,228f,10f,muted,true); text(c,"$best",278f,258f,26f,white,true)
            rect(c,22f,289f,474f,500f,color("#263d49"),10f); text(c,"TU TABLERO",38f,310f,10f,muted,true); text(c,"8 × 8",448f,310f,10f,muted,true)
            for(y in 0..7) for(x in 0..7) { val px=38f+x*55; val py=322f+y*55; rect(c,px+1,py+1,53f,53f,if((x+y)%2==0) color("#203944") else color("#1c3440")); if(board[y][x]!=0)tile(c,px,py,55f,board[y][x]) }
            if(selected>=0 && previewX>=0 && previewY>=0) { val p=pieces[selected]; if(p!=null) for((dx,dy) in p.shape) { val x=previewX+dx; val y=previewY+dy; if(x in 0..7 && y in 0..7) tile(c,38f+x*55,322f+y*55,55f,if(fits(p,previewX,previewY)) p.color else color("#ec7979")) } }
            text(c,"✦    HAZ ESPACIO PARA LO QUE VIENE    ✦",115f,783f,10f,muted,true); text(c,"Tus piezas ✦",22f,819f,20f,white,true); text(c,"Arrastra una pieza hasta el tablero",22f,838f,12f,muted); text(c,"${pieces.count { it!=null }} / 3",451f,823f,12f,lime,true)
            for(i in 0..2) { val x=22f+i*161; rect(c,x,851f,152f,96f,if(selected==i) color("#35544a") else panel,8f); val p=pieces[i] ?: continue; val w=p.shape.maxOf { it.first }+1; val h=p.shape.maxOf { it.second }+1; val s=min(24f,72f/max(w,h)); val ox=x+(152-w*s)/2; val oy=851+(96-h*s)/2; for((dx,dy) in p.shape) tile(c,ox+dx*s,oy+dy*s,s,p.color) }
            canvas.restore()
        }
        private fun deal(){ for(i in 0..2) pieces[i]=Piece(shapes.random(),colors.random()) }
        private fun fits(p:Piece,x:Int,y:Int)=p.shape.all { (dx,dy) -> x+dx in 0..7 && y+dy in 0..7 && board[y+dy][x+dx]==0 }
        private fun canFit(p:Piece)=(0..7).any { y -> (0..7).any { x -> fits(p,x,y) } }
        private fun place(x:Int,y:Int) { if(selected<0 || ended)return; val p=pieces[selected] ?: return; if(!fits(p,x,y))return
            for((dx,dy) in p.shape) board[y+dy][x+dx]=p.color; score+=p.shape.size
            val rows=(0..7).filter { row -> (0..7).all { board[row][it]!=0 } }; val cols=(0..7).filter { col -> (0..7).all { board[it][col]!=0 } }
            for(row in rows) for(col in 0..7) board[row][col]=0; for(col in cols) for(row in 0..7) board[row][col]=0; score+=(rows.size+cols.size)*10
            pieces[selected]=null; selected=-1; previewX=-1; previewY=-1; if(pieces.all { it==null }) deal(); if(score>best){best=score; getPreferences(MODE_PRIVATE).edit().putInt("best",best).apply()}; invalidate()
            if(pieces.filterNotNull().none { canFit(it) }) { ended=true; AlertDialog.Builder(this@MainActivity).setTitle("¡Buen intento!").setMessage("No queda espacio para las piezas disponibles.\nPuntuación: $score").setPositiveButton("Jugar de nuevo") { _,_ -> reset() }.setCancelable(false).show() }
        }
        private fun reset(){board=Array(8){IntArray(8)};score=0;selected=-1;previewX=-1;previewY=-1;ended=false;deal();invalidate()}
        override fun onTouchEvent(event:MotionEvent):Boolean { val x=(event.x-offsetX)/scaleFactor; val y=(event.y-offsetY)/scaleFactor
            when(event.actionMasked){ MotionEvent.ACTION_DOWN -> { if(x in 452f..496f && y in 18f..58f){AlertDialog.Builder(this@MainActivity).setMessage("¿Empezar una partida nueva?").setPositiveButton("Sí"){_,_->reset()}.setNegativeButton("No",null).show();return true}; if(y in 851f..947f && x>=22 && x<496){val i=((x-22)/161).toInt(); if(i in 0..2 && pieces[i]!=null){selected=i;dragging=true;invalidate()};return true}; if(selected>=0 && x>=38 && x<478 && y>=322 && y<762){place(((x-38)/55).toInt(),((y-322)/55).toInt());return true};return true }
                MotionEvent.ACTION_MOVE -> { if(dragging && selected>=0){previewX=kotlin.math.floor((x-38)/55).toInt();previewY=kotlin.math.floor((y-322-100)/55).toInt();invalidate()};return true }
                MotionEvent.ACTION_UP -> { if(dragging && selected>=0 && previewX>=0 && previewY>=0)place(previewX,previewY);dragging=false;previewX=-1;previewY=-1;invalidate();performClick();return true }
                MotionEvent.ACTION_CANCEL -> {dragging=false;previewX=-1;previewY=-1;invalidate();return true} }
            return true }
        override fun performClick():Boolean {super.performClick();return true}
    }
}
