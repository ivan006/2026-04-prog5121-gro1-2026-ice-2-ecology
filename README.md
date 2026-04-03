# PROG - ICE Task 2 - Team Ecology Sim

- [Section 1: System Design Overview](#section-1-system-design-overview)
  - [Brief description](#brief-description)
  - [A Simple Diagram Of The User Flow](#a-simple-diagram-of-the-user-flow)
  - [How We Divided Work](#how-we-divided-work)
- [Section 2: Role and Feature Breakdown](#section-2-role-and-feature-breakdown)
  - [Ivan (Foundational code (including home screen) and plant dynamics)](#ivan-foundational-code-including-home-screen-and-plant-dynamics)
    - [Merge Requests](#merge-requests)
  - [Guy Glossoti (Herbivore Dynamics)](#guy-glossoti-herbivore-dynamics)
    - [Merge Request](#merge-request)
  - [Zubair Abrahams (Predator Dynamics)](#zubair-abrahams-predator-dynamics)
    - [Merge Request](#merge-request-1)
  - [Finn (Animations)](#finn-animations)
    - [Merge Request](#merge-request-2)
- [Section 3: Collaboration and Workflow](#section-3-collaboration-and-workflow)
  - [Branching and Merging Strategy](#branching-and-merging-strategy)
  - [Commit Proof](#commit-proof)
  - [Team Workflow Reflections](#team-workflow-reflections)
    - [Guy's Comment](#guys-comment)
    - [Zubair's Comment](#zubairs-comment)
    - [Ivan's Comment](#ivans-comment)
- [Product Screenshots](#product-screenshots)
  - [Home Screen (With Existing Simulations)](#home-screen-with-existing-simulations)
  - [New World Creation Page](#new-world-creation-page)
  - [Start of a Simulation](#start-of-a-simulation)
  - [After 34 Seconds](#after-34-seconds)
  - [After 1 minute](#after-1-minute)
  - [After 1 minute and 20 seconds](#after-1-minute-and-20-seconds)
  - [After 1 minute and 40 seconds](#after-1-minute-and-40-seconds)
  - [After 1 Minute 50 seconds](#after-1-minute-50-seconds)
  - [After 2 minutes](#after-2-minutes)
  - [After 3 Minutes](#after-3-minutes)
  - [Graphs for 2 Minutes](#graphs-for-2-minutes)

## Section 1: System Design Overview

### Brief description

The idea was to simulate a 3 level trophic system including a plant type, a herbivore animal type and a predator animal type. The long term vision for this project was to eventually extend to involve natural selection. But baby steps.

### A Simple Diagram Of The User Flow

![](/readme/ice_1.png)

### How We Divided Work

As the founder of the idea and the 1 with the most coding experience I, Ivan, took the lead during a planning discussion with Guy. I said that we will have to split work sequentially given this project is starting from scratch and can do things in parallel. We figured out the below plan:

1\. Foundational code and plant dynamics - Assigned to me Ivan

2\. Herbivore Dynamics - Assigned to Guy

3\. Predator Dynamics - Assigned to Zubair

4\. Animations - Assigned to Finn

## Section 2: Role and Feature Breakdown

### Ivan (Foundational code (including home screen) and plant dynamics)

Learning

I learned a lot about all the challenges nature has to solve when creating species in a way that populations can stabilize. And the importance of the following factors when in support of that goal: attack rate, defence rate, speed, sight distance, metabolism (not added), hide (not added), nutrition rate (not added)

Challenges

Some team members made multiple branches which made it confusing which was their final branch. I had to ask them for clarity to resolve it. Also it seemed some of the team didn't understand my intent with branching, which was my mistake. So had to resolve some merge conflicts.

#### Merge Requests

I did multiple things because I kept having new ideas like the idea to add a home menu and then graphs, but I also wanted to keep the team up to date because my layer was foundational and urgent.

1.  [https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/1](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/1&sa=D&source=editors&ust=1775238111809626&usg=AOvVaw2udI5WBnaHMiP0n_MjjC8c)
2.  [https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/2](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/2&sa=D&source=editors&ust=1775238111809853&usg=AOvVaw2qbi0BQ9F82LygsVUSsOP4)
3.  [https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/3](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/3&sa=D&source=editors&ust=1775238111810034&usg=AOvVaw2C9aboAhTO0LLovlhK-s65)
4.  [https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/4](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/4&sa=D&source=editors&ust=1775238111810382&usg=AOvVaw2H6BGONyrY9fsmk-BX29a1)
5.  [https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/5](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/5&sa=D&source=editors&ust=1775238111810588&usg=AOvVaw32B6oT9mqIFAmQZcQOCfQd) 

### Guy Glossoti (Herbivore Dynamics)

Learning

I added in the Prey.java and PreyRenderer.java files which implements the prey object within the simulation adding things such as tracking to a grass block to eating it and reproducing. A problem at first was having to understand the code my peers had handed to me and how we combatted this was the creation of a hand over doc so that I could read the code easier with descriptions of what each function/file does. Communication is a cornerstone of any group project and so after learning how to effectively communicate with a team I would increase the number of times I would speak to the team so that everyone is even more on top of things and there are less questions within the team.

#### Merge Request

[https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/11/changes](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/11/changes&sa=D&source=editors&ust=1775238111811802&usg=AOvVaw2ZBGGSFN2b0D-ee2S3Iswn) 

### Zubair Abrahams (Predator Dynamics)

Learning

During the process of coding my section of the program I’ve learnt how to utilize oop programming to a better extent and how to utilize elements from other classes that share similar functions. For instance the class Prey.java is coded in a way to hunt and kill any grass entities in order to reproduce. I had to code Carnivore.java which serves the purpose to hunt and kill herbivores (Prey) in order to reproduce. I derived some of my code, while adapting it, from the Prey class to cut down on time of finishing my code.

Highlight

One of the things that I really enjoyed coding was the CarnivoreRenderer.Java, where I was able to ‘draw’ a fox to replicate all Carnivore entities. This was really enjoyable as each body part of the animal’s face is configurable to the programmers choice. The size, color and shape is all customizable which can help not only demonstrate a programmer's skill, but also their creativity.

Challenges

The only challenge I faced was implementing the Carnivore feature(s) i into the World.java file where i had to add carnList, getCarnivorePopulation(), spawnInitialCarnivores(), and carnivore ticking thing, i kept on getting errors until i got it right after a while.

#### Merge Request

[https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/12](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/12&sa=D&source=editors&ust=1775238111813646&usg=AOvVaw2_YOuzkCNfomiQka89selN) 

### Finn (Animations)

Learning

In this ice task, I was really able to explore and broaden my understanding of Java

and GITHUB. Working with a team taught me a lot, both with the coding itself and

with learning how to work in a team when it comes to programming. I now have a

much better understanding of why github is so important when working in a team and

also why things like writing proper comments In your code are so important for the

people in your team to understand what you have done.

#### Merge Request

[https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/14/changes](https://www.google.com/url?q=https://github.com/EMWCCN/prog5121-gro1-2026-ice-2-ecology/pull/14/changes&sa=D&source=editors&ust=1775238111815128&usg=AOvVaw2HDeeDJ3AKKsnWHhSF-46F) 

## Section 3: Collaboration and Workflow

### Branching and Merging Strategy

As the 1 taking the lead I decided we should use gitflow branching practice instead of the older and more dated github flow method.

### Commit Proof

![](/readme/ice_3.png)

### Team Workflow Reflections

#### Guy's Comment

We were all over the place when it came to how we wanted our workflow until we all made our own branches and had a master. What could've gone better is maybe having more handover docs so people could understand the code more cuz I think u only did one

#### Zubair's Comment

I think we also weren't as coordinated, everyone just did there own thing when they wanted to not a lot of communication

#### Ivan's Comment

Definitely needed to explain branching to the team better.

## Product Screenshots

#### Home Screen (With Existing Simulations)

![](/readme/ice_4.1.png)

#### New World Creation Page

![](/readme/ice_4.2.png)

#### Start of a Simulation

![](/readme/ice_4.3.png)

#### After 34 Seconds

![](/readme/ice_4.4.png)

#### After 1 minute

![](/readme/ice_4.5.png)

#### After 1 minute and 20 seconds

![](/readme/ice_4.6.png)

#### After 1 minute and 40 seconds

![](/readme/ice_4.7.png)

#### After 1 Minute 50 seconds

![](/readme/ice_4.8.png)

#### After 2 minutes

![](/readme/ice_4.9.png)

#### After 3 Minutes

![](/readme/ice_4.10.png)

#### Graphs for 2 Minutes

![](/readme/ice_4.11.png)
