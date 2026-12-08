# Campeonato de Robôs — Atividade 3 (JDBC)


INSTRUÇÕES PARA RODAR: 

PROGRAMA ESTA NO src/Exercicio_Avaliativo 

Requisitos: 

Java JDK instalado; 
Servidor mysql ou mariadb
Mysql Workbench 

Peguei o mesmo driver JDBC que o professor disponibilizou no projeto, está disponível na pasta lib. 

Entre no workbench e execute o script que está em campeonato.sql, que está na pasta principal do meu projeto (esse script vai criar o banco campeonato_robos e a tabela com as restrições) 

Para configurar a conexão, tem um arquivo chamado conection.properties: 

<img width="788" height="646" alt="image" src="https://github.com/user-attachments/assets/f10cf53a-b5b1-4a6b-8080-6899d2c45103" />

url: endereço, nome, porta do bd.
usuario: usuario do seu banco
senha: senha utilizada na conexão do bd.

Se não tiver senha, como meu caso, deixar em branco.


Em uma estratégia preservar as credenciais, coloquei o arquivo conection.properties no gitignore, ele não vai subir pro github, o que vai
subir é o connection.properties.exemplo, esse você vai fazer uma copia e tirar o .exemplo e colocar as credenciais, assim: 
<img width="312" height="87" alt="image" src="https://github.com/user-attachments/assets/554b280d-c897-487c-879b-21bf02e97dcb" />



Execução: 

Abra a pasta completa no vs code, acesse src/exercicio_avaliativo
Abrir o arquivo main.java
Clique em run, o arquivo settings.json, localizado na pasta .vscode, configura os diretórios do projeto e indica a localização do driver JDBC.

Depois, é só abrir o seu banco de dados e executar o comando para usar o schema criado e select * from na tabela robo.


SEGUE MEUS TESTES DA APLICAÇÃO: 


CADASTRO DOS PARTICIPANTES DOS TRÊS TIPOS: 

<img width="710" height="513" alt="image" src="https://github.com/user-attachments/assets/e3287ce3-97a2-4a39-9bae-5b572e9163bd" />


(Não printei a parte do menu novamente, para não ficar redudante) 

<img width="732" height="780" alt="image" src="https://github.com/user-attachments/assets/8d4e80b8-9bda-4843-ae05-b14d9a05e235" />


Integração com o banco de dados funcionando: 
<img width="877" height="451" alt="image" src="https://github.com/user-attachments/assets/04f34150-450b-4984-b989-299f3721558e" />


Para mostrar a persistência dos dados, encerrei o programa, retornei e tentei cadastrar o código 1 novamente, ele validou e não permitiu: 

<img width="813" height="701" alt="image" src="https://github.com/user-attachments/assets/a06866f8-6186-4ed7-86f6-57fd6134bb3c" />



Realizei um combate: 

<img width="616" height="799" alt="image" src="https://github.com/user-attachments/assets/54de79e6-4bd6-4a81-a708-dd1b05ca060e" />


Computou corretamente no banco de dados: 
<img width="969" height="171" alt="image" src="https://github.com/user-attachments/assets/df92979f-fcc1-44b1-bb46-2c6be4cd4445" />


Recuperação de energia:

<img width="649" height="391" alt="image" src="https://github.com/user-attachments/assets/14c1c08f-d712-4ae0-b7d7-c1bf3ecd2290" />

Atualizou no banco de dados também: 
<img width="738" height="135" alt="image" src="https://github.com/user-attachments/assets/c016df8e-7284-4c32-b5bb-015696f41e49" />


Vou adicionar um Robo com o nome roberto e depois exclui-lo: 
<img width="643" height="519" alt="image" src="https://github.com/user-attachments/assets/0b9211b8-055d-41e7-ada0-1e1870b86812" />

<img width="766" height="146" alt="image" src="https://github.com/user-attachments/assets/e70ded6d-d469-41db-99f4-0ba78df4a1d4" />


<img width="624" height="271" alt="image" src="https://github.com/user-attachments/assets/4512f5e4-b647-42c3-915e-c2cf69461ad6" />
<img width="761" height="144" alt="image" src="https://github.com/user-attachments/assets/c7f07b6c-37d1-48ea-aacc-2ab988a46fe3" />


Encerrei e abri novamente o programa, e persistiu os dados: 
<img width="925" height="664" alt="image" src="https://github.com/user-attachments/assets/e97aa903-f07c-4dda-81b7-489ebe537a42" />
<img width="656" height="148" alt="image" src="https://github.com/user-attachments/assets/d30a675e-1cbc-46fc-b371-4cd12ebd9723" />



Para fazer o teste controlado, utilizei uma variável booleana que provoca uma falha após a atualização do primeiro robô, ao ocorrer essa exceção, o rollback desfaz a atualização realizada, impedindo que apenas um dos participantes tenham seus dados atualizados no banco, no caso a variavel é 
private boolean simularFalha, para testar, coloco ela como true. 

alterado p/ true: 
<img width="1013" height="178" alt="image" src="https://github.com/user-attachments/assets/ed0175da-99d2-494b-bec8-598bb6a759bd" />

Banco antes: 

<img width="649" height="169" alt="image" src="https://github.com/user-attachments/assets/2ace2df2-4bf3-4656-a6a2-ba4160058e3d" />

Erro e ativação do rollback: 

<img width="1081" height="193" alt="image" src="https://github.com/user-attachments/assets/1725863b-c4b4-4665-a023-a89dead9fcc8" />


Banco depois, rollback funcionou: 

<img width="608" height="149" alt="image" src="https://github.com/user-attachments/assets/e5b7b262-7efb-460c-b373-7fe317a08480" />





Encapsulamento: 


Preservei o encapsulamento mantendo os atributos dos robôs privados e utilizando métodos para acessar e mudar seus valores.. a classe RoboDao utiliza esses métodos para obter dados que serão armazenados no banco. 


Reconstrução dos objetos: 

Durante a consulta ao banco de dados, a coluna "tipo" é utilizada para identificar qual subclasse deve ser instanciada. Após a criação do objeto, seus atributos são restaurados com os valores armazenados no banco de dados, mantendo o histórico de cada participante e funcionamento do polimorfismo. 


Consistência dos dados: 
Para garantir a consistência dos dados, o código realiza transações durante os combates, o commit confirma a atualização, enquanto o rollback desfaz a alteração caso tenha algum erro (como na variável que usei para provocar uma falha controlada), sendo assim, caso tenha alguma falha, o rollback é acionado, os objetos alterados são descartados e os dados são consultados novamente no banco. 


Persistência:  

A conexão com o banco de dados é realizada através do driver JDBC, utilizando a classe Conexão, as operações de inclusão, consulta, atualização e exclusão ficam concentradas na classe RoboDAO, mantendo os comandos SQL separados das regras do campeonato. 

