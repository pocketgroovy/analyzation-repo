(function () {
    'use strict';
    var myapp = angular.module('BijinApp', []);
    myapp.controller('QCastController', function(){
        var ctrl = this;
        ctrl.init = function (randomCastList) {
            ctrl.randomCastList = randomCastList;
        }
    });
})();
