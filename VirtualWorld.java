class GodOfTheGod extends Thread{
	String caller;
	GodOfTheGod(String caller){
		this.caller=caller;
	}
    public void run(){
			if(caller=="Pardha")
				while(true)
					System.out.println("Pardha--->Krishna");
    		if(caller=="ParamaYogi")
				while(true)
					System.out.println("ParamaYogi--->Yogiswar");
	     	if(caller=="Venkata")
				while(true)
					System.out.println("Venkata--->OurMaster...OurGod...");
    }
}
class VirtualWorld{
	public static void main(String[] args){
		System.out.println("Krishnam Vande Jagadgurum");
		GodOfTheGod pardha=new GodOfTheGod("Pardha");
		GodOfTheGod yogi=new GodOfTheGod("ParamaYogi");
	    GodOfTheGod venkata=new GodOfTheGod("Venkata");
		pardha.start();
		yogi.start();
		venkata.start();
		try{
			pardha.join();
			yogi.join();
			venkata.join();
		}catch(InterruptedException e){e.printStackTrace();}
        System.out.println("Krishna will bring Happy,Knowledge and Victory");   		
	}
}	
 			
		
