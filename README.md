# Heuristic algos for TSP
Set of algos to solve TSP problem. Algos are not optimized - lots of operations that 
can be cached are repeatedly evaluated, for example length of the route calculation.
The purpose is mainly to illustrate how algos work.

Some algo index cities from 0 other from 1.

## Install
Import/open as maven projet and run from there ;) 

## Anto colony algo
``AntColony`` class

## Genetic algo
``Genetic`` class

## Simulated annealing
``SimulatedAnnealing`` class

## Running algos
### Command line
``TspAlgos`` commandline algo

### Visual tool
visualized algos - currently city nums are hard-coded (10) and also 
app window is size is hardcoded and mapped (1:1) to city coordinates.

``TspVizualizator`` javafx app
please specify path to javafx libraries as VM options/ program arguments

```
 --module-path=/usr/share/openjfx/lib --add-modules=javafx.base,javafx.controls,javafx.fxml,javafx.graphics,javafx.media,javafx.swing,javafx.web 
```

More info:
[https://openjfx.io/](https://openjfx.io/)

#### Options

Select algo from combo box:
- ACO - ant colony algo
- G - genetic algo 
- SA - simulated annealing

Buttons
- start - starts algo
- step - performs one algo step
- reset - defines new TPS problem
- stop - stops algo
- clear - erases graphics


Text fields
- dist - the shortest distance
- step - number of steps
