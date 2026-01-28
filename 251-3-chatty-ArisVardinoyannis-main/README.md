[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/JiQqm8QU)
[![Open in Codespaces](https://classroom.github.com/assets/launch-codespace-2972f46106e565e64193e422d61a12cf1da4916b45550586e14ef0a7c637dd04.svg)](https://classroom.github.com/open-in-codespaces?assignment_repo_id=19126743)
# Programming Assignment: Chatty Chat Chat
## COSC 2020 - Advanced Programming

- [Goals](#goals)
- [Description](#description)
- [Specification and requirements](#specification-and-requirements)
   - [Specification](#specification)
   - [Requirements](#requirements)
- [Grading rubric](#grading-rubric)

## Goals

To complete this assignment, you will
- Express a message-passing use case in a UML diagram
- Describe an object-oriented program of your design in a UML diagram
- Implement a simple server-client program in Java
  - Use Java sockets to establish network connections
  - Use Java Threads to manage concurrent program tasks
  
## Description

We take for granted a computer's ability to perform multiple tasks at once. You may well
be reading this specification within a tab of your web browser while another tab fetches
your email from a server, or another program plays your favorite music. This *concurrent*
exeuction is a key feature of modern computing and has been a core part of the Java
language since its initial release.

Networked computer applications (especially those supported by the Internet) play an
equally central role in our computer use today. Concurrent execution is unavoidable in
networked applications, where different processes must communicate asynchronously to 
accomplish their task.

## Specification and requirements

In this assignment you will implement your very own internet chat protocol - the
ChattyChatChat (CCC) protocol. The protocol governs how a single ChattyChatChat server
mediates connections between any number of ChattyChatChat clients as they communicate
with one another.

#### Boring historical context

The idea of text-based messaging has been around (almost) as long as networked computers
have, with early builitin board servers (BBS) and Usenet protocols allowing threaded
discussion. The first widely-used real-time chat protocal was [Internet Relay Chat
(IRC)](https://en.wikipedia.org/wiki/Internet_Relay_Chat), which was developed in 1988 
and [standardized in 1993](https://tools.ietf.org/html/rfc1459).

### Specification

You will implement the CCC protocol by writing two Java classes: 
- `ChattyChatChatServer`, which provides a `main` run on a single computer (the "server") 
  and mediates communication between the clients.
- `ChattyChatChatClient`, which provides a `main` run on each of the client computers and
  handles connecting to the server; and sending and receiving messages.

#### Starting the `ChattyChatChatServer`

The chat server is run by invoking the `ChattyChatChatServer` class. A single command-line
argument must be provided to the program specifying the port for the server to listen on.
For example, the server would start and bind to port `9876` with the command-line
invocation:
```
$ java ChattyChatChatServer 9876
```
The operator of the server would publish their hostname and the selected port so that
clients can connect to the running server.

#### Starting the `ChattyChatChatClient`

The chat client is run by invoking the `ChattyChatChatClient` class. Two command-line
arguments must be provided to the program specifying the hostname of the server and the
port the server is listening on. For example, a client could start and connect to a server
running on the local machine (`localhost`) at port `9876` with the command-line invocation:
```
$ java ChattyChatChatClient localhost 9876`
```
Note that the server would need to be running for such a connection to succeed.

#### CCC protocol and commands

The CCC protocol establishes a single "chat room" containing all connected clients. Generally,
a message typed by one client is relayed to all other connected clients.

A client may also type a *chat command* to request a special behavior of the server
- `/nick <name>` sets the client's *nickname* to the specified string. For example,
  ```
  /nick cosc2020student
  ```
  would set the user's nickname to `cosc2020student`.
  - A client is not required to set a nickname at any time
  - A client may use the `/nick` command more than once; each use of the command replaces
    the previous nickname with the new one
  - Nicknames do not contain spaces; a client who types
    ```
    /nick cosc2020student these words may be discarded
    ```
    would receive the same nickname as the previous example
  - Nicknames are *not* unique on the server; the should take no action to prevent duplicate
    nicknames between users
- `/dm <nickname> <message>` sends the message to any user who has the indicated nickname.
  For example,
  ```
  /dm cosc2020student This is a secret message
  ```
  should deliver the message `This is a secret message` to any client with the nickname
  `cosc2020student`
  - If multiple clients have set the indicated nickname, the message should be sent to *all*
    such clients
  - If no clients have set the indicated nickname, the message should be sent to nobody
- `/quit` indicates that the client is disconnecting from the server and closing their program.
  - The server should close their side of the connection to this client and clean up any
    associated resources
  - The client process should terminate (i.e., the client would return to their shell prompt)
    after sending this message
  - Any characters appearing after the `/quit` may be ignored; a client who types
    ```
    /quit these words may be discarded
    ```
    should still disconnect and quit.
    
Any other inputs (including those which begin with a `/` but not matching the above commands)
should be considered a regular message and relayed to all other connected clients.

A client expects to begin typing messages immediately after a successful connection; the server
must not require a particular input or inputs before such a message can be sent.

#### Provided files

Your repository contains several files related to project organization and grading:
- The directory `.github` which contains the configuration files for running the Autograder
- `README.md` which contains the project specification (and is what you're reading now!)
- `.gitignore` which contains rules for files git should NOT track (e.g., `*.class` bytecode
  files)

You *should not* edit these files, as doing so might break the Autograder and delay
feedback/grading of your project.

#### A helpful `String` member method

The [`java.lang.String`](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/lang/String.html)
class provides the member method
[`String.split(String, int)`](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/lang/String.html#split(java.lang.String,int)),
which returns a `String[]` array of substrings.
- The first argument is the *delimeter* used to divide the string; this delimeter is not
  included in an element of the return array.
- The second argument indicates the maximum length of the return array; the `String` is
  split into this many (or fewer) pieces.
  
For example, consider the code snippet below:
```
String msg = "/dm re268 hello world";
String[] words = msg.split(" ", 3);
```
The array `words` would have three elements: `"/dm"`, `"re268"`, and `"hello world"`.

#### Testing hostnames, ports, and IDE settings

You may choose to test your server/client code locally (with both processes running on your
local machine). A few tips for doing so are provided below:
- The hostname `localhost` will resolve to the IP address `127.0.0.1`; this is the
  "self-referential" address that refers to the current machine.
- If you are running your code from within an IDE, you will (generally) specify command-line
  arguments within a "run configuration" for a particular class. To do this in Eclipse:
  - Open Eclipse and select your project from the "Project Explorer"
  - From the Eclipse menu, choose "Run -> Run Configurations" to open the settings modal.
  - In the list of run configurations on the left side, locate the class you want to
    configure (either `ChattyChatChatClient` or `ChattyChatChatServer`) and select it
  - Once selected (so the class name appears in the "Name" field), click the "Arguments"
    tab just below.
  - In the "Program arguments" box, type the argument(s) the program would receive
    - E.g., typing `localhost 9876` in this box would provide those arguments to your program

Similar to C++, the command-line arguments are provided to your program through the
`String[] args` parameter of `main`. Unlike C++, the first element of this parameter array is
the first *true* command-line argument (i.e., the command name is not included in this array).

### Requirements

You will create at least two source code files within your repository:
- `ChattyChatChatServer.java` which implements the class `ChattyChatChatServer`
   - This class must provide a `main` method which provides the *server-side* entry point
     for the project.
- `ChattyChatChatClient.java` which implements the class `ChattyChatChatClient`
   - This class must provide a `main` method which provides the *client-side* entry point
     for the project.
     
You may also create additional source code files which implement classes that help with either
server- or client-side behaviors. The number, name, and behavior of these classes will depend
on your design for the project.

## Grading rubric

This assignment is autograded using GitHub Actions, which run each time you push one or more
commits to GitHub. You can see the results of individual test cases by reviewing the grading
script output.

Points awarded for source code style will be awarded by hand (in Canvas) after the project
deadline.

Your score for this assignment is determined according to the following rubric:

Amazing Feat           | Description                                                                     | Points Awarded 
---                    |---                                                                              | :---:
**`ChattyChatChatServer` class tests** |
`test-server-exists`   | Your repository contains a file named `ChattyChatChatServer.java`               | 5
`test-server-compiles` | Your `ChattyChatChatServer.java` compiles without error                         | 5
`test-server-one`      | Your `ChattyChatChatServer` accepts a single connection                         | 10
`test-server-many`     | Your `ChattyChatChatServer` accepts multiple connections                        | 10
**`ChattyChatChatClient` class tests** |
`test-client-exists`   | Your repository contains a file named `ChattyChatChatClient.java`               | 5
`test-client-compiles` | Your `ChattyChatChatClient.java` compiles without error                         | 5
`test-client-connects` | Your `ChattyChatChatClient` connects to a test server                           | 10
**Server-client connection tests**     |
`test-connect-one`     | One client instance connects to your server without error                       | 5
`test-connect-two`     | Two client instances connect and pass a public message correctly                | 10
`test-connect-many`    | Many client instances connect and pass a public message correctly               | 10
`test-quit`            | The `/quit` command disconnects a single connected client                       | 10
**Direct message tests**               |
`test-dm-none`         | The `/dm` command works correctly when no clients set the target nickname      | 5
`test-dm-one`          | The `/dm` command works correctly when one client sets the target nickname      | 10
`test-dm-many`         | The `/dm` command works correctly when multiple clients set the target nickname | 10
**Hand-graded tests**  |
                       | Your source code uses a consistent style and has basic Javadoc-style comments   | 10
**Total Points**       |                                                                                 | 120