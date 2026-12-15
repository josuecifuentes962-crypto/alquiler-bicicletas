import {Component, inject} from '@angular/core';
import {bootstrapApplication} from '@angular/platform-browser';
import {provideHttpClient,HttpClient} from '@angular/common/http';
import {ReactiveFormsModule,FormBuilder,Validators} from '@angular/forms';
import {RouterOutlet,provideRouter} from '@angular/router';
import {CommonModule} from '@angular/common';
@Component({standalone:true,imports:[CommonModule,ReactiveFormsModule],templateUrl:'./alquiler.html'})
class AlquilerComponent {
 private http=inject(HttpClient); private fb=inject(FormBuilder);
 token=sessionStorage.getItem('token')||''; role=sessionStorage.getItem('role')||''; error=''; rows:any[]=[]; bikes:any[]=[]; editing:number|null=null;
 loginForm=this.fb.nonNullable.group({username:['',Validators.required],password:['',Validators.required]});
 form=this.fb.nonNullable.group({codigo:['',[Validators.required,Validators.pattern('ALQ-[0-9]{4}')]],usuarioCedula:['',[Validators.required,Validators.pattern('[0-9]{10}')]],fechaInicio:['',Validators.required],horas:[1,[Validators.required,Validators.min(1),Validators.max(12),Validators.pattern('[0-9]+')]],estado:['ACTIVO',Validators.required],bicicletaId:[0,[Validators.required,Validators.min(1)]]});
 fields=[{key:'codigo',label:'Código',type:'text'},{key:'usuarioCedula',label:'Cédula',type:'text'},{key:'fechaInicio',label:'Fecha de inicio',type:'datetime-local'},{key:'horas',label:'Horas (1 a 12)',type:'number'}];
 constructor(){if(this.token)this.load();} get headers(){return {Authorization:'Bearer '+this.token};}
 fail(e:any){this.error=e.error?.mensaje||'Error HTTP '+e.status; if(e.error?.campos)this.error+=': '+Object.values(e.error.campos).join(', ');if(e.status===401)this.logout();}
 login(){this.error='';this.http.post<any>('/api/auth/login',this.loginForm.getRawValue()).subscribe({next:r=>{this.token=r.token;this.role=r.role;sessionStorage.setItem('token',r.token);sessionStorage.setItem('role',r.role);this.load();},error:e=>this.fail(e)});}
 logout(){this.token='';this.role='';sessionStorage.clear();this.rows=[];this.bikes=[];this.reset();}
 load(){this.http.get<any[]>('/api/v1/alquileres',{headers:this.headers}).subscribe({next:r=>this.rows=r,error:e=>this.fail(e)});this.http.get<any[]>('/api/v1/bicicletas',{headers:this.headers}).subscribe({next:r=>this.bikes=r,error:e=>this.fail(e)});}
 edit(id:number){this.error='';this.http.get<any>('/api/v1/alquileres/'+id,{headers:this.headers}).subscribe({next:r=>{this.editing=id;this.form.patchValue({...r,fechaInicio:r.fechaInicio.slice(0,16)});},error:e=>this.fail(e)});}
 reset(){this.editing=null;this.form.reset({codigo:'',usuarioCedula:'',fechaInicio:'',horas:1,estado:'ACTIVO',bicicletaId:0});}
 save(){if(this.form.invalid)return;this.error='';let body=this.form.getRawValue();let req=this.editing===null?this.http.post('/api/v1/alquileres',body,{headers:this.headers}):this.http.put('/api/v1/alquileres/'+this.editing,body,{headers:this.headers});req.subscribe({next:()=>{this.reset();this.load();},error:e=>this.fail(e)});}
 remove(id:number){if(!confirm('¿Eliminar alquiler?'))return;this.http.delete('/api/v1/alquileres/'+id,{headers:this.headers}).subscribe({next:()=>{this.reset();this.load();},error:e=>this.fail(e)});}
}
@Component({selector:'app-root',standalone:true,imports:[RouterOutlet],template:'<router-outlet />'}) class App {}
bootstrapApplication(App,{providers:[provideHttpClient(),provideRouter([{path:'alquileres',component:AlquilerComponent},{path:'',redirectTo:'alquileres',pathMatch:'full'}])]});
